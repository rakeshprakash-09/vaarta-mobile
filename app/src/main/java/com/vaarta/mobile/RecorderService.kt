package com.vaarta.mobile

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Foreground mic recorder. 16 kHz mono PCM streams straight to the chosen live STT in 100 ms
 * blocks, so the transcript lands on screen while people talk. State lives in companion
 * flows so the Activity just collects them.
 */
class RecorderService : Service() {

    companion object {
        private const val ACTION_START = "start"
        private const val ACTION_STOP = "stop"
        private const val RATE = 16_000
        /** The live socket hard-stops at 10 minutes; reopen before that. */
        private const val SESSION_MS = 9 * 60 * 1000L
        /** Give the server a beat to emit the last finals after audioStreamEnd. */
        private const val FLUSH_MS = 1_200L
        /** Safety cap for a forgotten recording: it bills live-STT minutes and grows the spool ~115 MB/h. */
        const val MAX_SEC = 4 * 60 * 60
        /** Warn this long before the cap. */
        private const val WARN_SEC = 5 * 60

        val recording = MutableStateFlow(false)
        val liveText = MutableStateFlow("")     // committed finals
        val interim = MutableStateFlow("")      // the speaker's current sentence, still changing
        val level = MutableStateFlow(0f)
        val elapsedSec = MutableStateFlow(0)
        val status = MutableStateFlow("")
        /** Audio has stopped; the tail is being flushed, translated and summarised. The mic is off. */
        val finishing = MutableStateFlow(false)
        val stalled = MutableStateFlow(false)   // socket is down or rejected: nothing is being transcribed

        /** The meeting picked as "previous" for the running recording. The recording screen shows its items. */
        val prevId = MutableStateFlow("")

        fun start(c: Context, group: String = "", prev: String = "") =
            c.startForegroundService(
                Intent(c, RecorderService::class.java).setAction(ACTION_START)
                    .putExtra("group", group).putExtra("prev", prev)
            )

        fun stop(c: Context) =
            c.startService(Intent(c, RecorderService::class.java).setAction(ACTION_STOP))
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    @Volatile private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> if (job == null && !finishing.value) begin(intent.getStringExtra("group").orEmpty(), intent.getStringExtra("prev").orEmpty())
            ACTION_STOP -> if (running) stopNow()
        }
        return START_NOT_STICKY
    }

    /** Stop is felt at once: the mic screen closes now, and the slow work (flush, summary) runs behind it. */
    private fun stopNow() {
        running = false
        finishing.value = true
        status.value = "Finishing…"
        recording.value = false
    }

    private var startGroup = ""

    private fun begin(group: String, prev: String) {
        startGroup = group
        prevId.value = prev
        running = true
        recording.value = true
        liveText.value = ""
        interim.value = ""
        elapsedSec.value = 0
        status.value = "Recording…"
        stalled.value = false
        sweepSpool()
        val n = notification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        } else {
            startForeground(1, n)
        }
        // Keeps the CPU awake so the battery manager does not freeze the mic loop. Timeout = cap + finish margin.
        wake = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "vaarta:rec")
            .apply { acquire((MAX_SEC + 15 * 60) * 1000L) }
        job = scope.launch { recordLoop() }
    }

    private var wake: PowerManager.WakeLock? = null

    private suspend fun recordLoop() = coroutineScope {
        val stt = Store.cfg(this@RecorderService, "stt")
        val llm = Store.cfg(this@RecorderService, "llm")
        val lang = Store.lang(this@RecorderService)
        val blocks = Channel<ByteArray>(Channel.UNLIMITED)   // one item per 100 ms of captured audio
        val text = Transcript()                              // the socket thread appends, the UI reads the flow
        val lock = Any()                                     // commit() runs on the socket thread and on ours
        val meeting = newMeeting(lang)
        // Audio always lands on disk first; the socket is just a consumer of it.
        val spool = runCatching { Spool(spoolFile(meeting.id)) }.getOrNull()
        if (spool == null) status.value = "No room to back up audio — gaps will be lost"
        var failures = 0
        var session: SttSession? = null

        /** The only door text enters the transcript by: a server final, or an interim rescued at a seam. */
        fun commit(raw: String, rescue: Boolean = false) {
            synchronized(lock) {
                interim.value = ""
                val all = text.add(raw, rescue) ?: return
                liveText.value = all
                // crash-safe: every final hits disk, so a kill mid-meeting keeps the transcript
                Store.update(this@RecorderService, meeting.id, create = meeting) { it.copy(transcript = all, durationSec = elapsedSec.value) }
            }
        }

        /** Ask the server to finalise the sentence in flight, then keep whatever it did not send. */
        suspend fun hangUp() {
            val s = session ?: return
            runCatching { s.finishStream() }
            delay(FLUSH_MS)
            runCatching { s.close() }
            session = null
            if (interim.value.isNotBlank()) commit(interim.value, rescue = true)
        }

        suspend fun open(): SttSession? = try {
            Stt.open(
                stt,
                lang,
                onInterim = { interim.value = it },
                onFinal = { t -> commit(t) },
            ).also { it.open(); it.awaitReady() }
        } catch (e: Exception) {
            failures++
            val why = e.message.orEmpty()
            val net = listOf("timeout", "timed out", "connect", "host", "network", "offline")
                .any { why.contains(it, ignoreCase = true) }
            status.value = if (net) "No connection — retrying" else "STT error: ${why.take(80)}"
            android.util.Log.w("Vaarta", "live STT failed (${failures}x): ${e.message}")
            delay(if (failures > 2) 3_000 else 700)
            null
        }

        val sender = launch {
            var openedAt = 0L
            var sent = 0L            // spool bytes a socket has accepted — the only replay offset
            try {
                for (signal in blocks) {
                    if (stt.key.isBlank()) continue
                    // At the session limit, warned off by goAway, or dead: hang up politely, keep the sentence.
                    val done = session?.let { it.goAway || it.closed.isCompleted } ?: false
                    if (session != null && (done || SystemClock.elapsedRealtime() - openedAt > SESSION_MS)) hangUp()
                    if (session == null) {
                        session = open()
                        openedAt = SystemClock.elapsedRealtime()
                    }
                    val live = session
                    if (live == null) { stalled.value = true; continue }
                    // Live audio and catch-up take the same path, so no byte is ever counted twice.
                    if (spool != null) {
                        sent = spool.drain(sent, live::send)
                        if (spool.written > sent) { runCatching { live.close() }; session = null }   // send failed
                    } else if (!live.send(signal)) {
                        runCatching { live.close() }; session = null
                    }
                    stalled.value = session == null
                    status.value = if (running) "Transcribing…" else "Finishing…"
                }
            } finally {
                // A socket died with audio still on disk: open one more, so the tail is transcribed, not lost.
                if (session == null && spool != null && sent < spool.written) session = open()
                session?.let { s -> if (spool != null) sent = spool.drain(sent, s::send) }
                hangUp()
                spool?.close()
            }
        }

        val rec = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            max(AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT), RATE * 2),
        )
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            status.value = "Microphone unavailable (busy?)"
            blocks.close(); sender.join()
            finish(meeting, text.toString(), 0, llm)
            return@coroutineScope
        }

        rec.startRecording()
        val block = ByteArray(AUDIO_BLOCK)         // 100 ms
        var samples = 0L

        while (running) {
            val n = rec.read(block, 0, block.size)
            if (n <= 0) continue
            samples += n / 2
            if ((samples - n / 2) / (RATE * 3600L) < samples / (RATE * 3600L)) buzz()   // each full hour
            elapsedSec.value = (samples / RATE).toInt()
            level.value = rms(block, n)
            val chunk = if (n == block.size) block.copyOf() else block.copyOf(n)
            if (spool != null) runCatching { spool.write(chunk, chunk.size) }   // disk first, socket second
            blocks.trySend(chunk)
            if ((samples - n / 2) / RATE < MAX_SEC - WARN_SEC && samples / RATE >= MAX_SEC - WARN_SEC) {
                buzz(); status.value = "Recording stops in 5 min (4 h limit)"
            }
            if (samples / RATE >= MAX_SEC && running) stopNow()   // cap hit: the normal stop path saves and summarises
        }
        rec.stop()
        rec.release()
        blocks.close()
        level.value = 0f
        sender.join()
        finish(meeting, text.toString(), (samples / RATE).toInt(), llm)
    }

    private fun spoolDir() = File(filesDir, "spool").apply { mkdirs() }
    private fun spoolFile(id: String) = File(spoolDir(), "$id.pcm")

    /** ponytail: only a failed summary leaves audio behind; sweep keeps that from growing without bound. */
    private fun sweepSpool() {
        val cutoff = System.currentTimeMillis() - 48 * 3600_000L
        spoolDir().listFiles()?.forEach { if (it.lastModified() < cutoff) it.delete() }
    }

    private fun newMeeting(lang: String) = Meeting(
        id = UUID.randomUUID().toString(),
        title = "Meeting " + SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date()),
        createdAt = System.currentTimeMillis(),
        durationSec = 0,
        lang = lang,
        transcript = "",
        summary = "",
        group = startGroup,
        prev = prevId.value,
    )

    private suspend fun finish(base: Meeting, transcript: String, durationSec: Int, llm: Cfg) {
        val spoken = listOf(transcript.trim(), interim.value.trim()).filter { it.isNotEmpty() }.joinToString("\n\n")
        interim.value = ""
        var m = base.copy(durationSec = durationSec, transcript = spoken)
        // The user may rename the meeting or move it to a group while the slow steps run. Each step
        // therefore changes only its own field, on the newest file. Saving `m` whole would undo the edit.
        m = Store.update(this, m.id, create = m) { it.copy(durationSec = durationSec, transcript = spoken) } ?: m
        if (m.transcript.isNotBlank() && llm.key.isNotBlank()) {
            val english = Store.outLang(this) == "english"
            var step = "Translation"
            try {
                if (english) {
                    status.value = "Translating…"
                    val tr = Llm.toEnglish(llm, m.transcript)
                    m = Store.update(this, m.id) { it.copy(transcript = tr) } ?: m.copy(transcript = tr)
                }
                step = "Summary"
                status.value = "Summarizing…"
                val sum = Llm.summarize(llm, m.transcript, english)
                m = Store.update(this, m.id) { it.copy(summary = sum) } ?: m.copy(summary = sum)
            } catch (e: Exception) {
                status.value = "$step failed: ${e.message?.take(100)}"
            }
        }
        // Transcript complete and summarised: the audio backup has done its job. A blank transcript
        // means the audio is the only record of the meeting, so it stays.
        if (m.summary.isNotBlank()) spoolFile(m.id).delete()
        status.value = if (m.transcript.isBlank()) "No speech detected" else "Saved"
        recording.value = false
        finishing.value = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /** Alarm usage: a meeting phone is often on silent, and notification vibration would be muted. */
    @Suppress("DEPRECATION")
    private fun buzz() {
        val v = getSystemService(Vibrator::class.java) ?: return
        v.vibrate(
            VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE),
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build(),
        )
    }

    private fun rms(b: ByteArray, n: Int): Float {
        var sum = 0.0
        var i = 0
        while (i + 1 < n) {
            val s = (b[i].toInt() and 0xff) or (b[i + 1].toInt() shl 8)
            sum += (s * s).toDouble()
            i += 2
        }
        return if (n < 2) 0f else min(1f, (sqrt(sum / (n / 2)) / 8000f).toFloat())
    }

    private fun notification(): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("rec", "Recording", NotificationManager.IMPORTANCE_LOW)
        )
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, RecorderService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, "rec")
            .setContentTitle("Vaarta is recording")
            .setContentText("Transcribing live with ${Providers.name(Store.cfg(this, "stt").provider)}")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .setContentIntent(open)
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .build()
    }

    override fun onDestroy() {
        wake?.takeIf { it.isHeld }?.release()
        running = false
        scope.cancel()
        recording.value = false
        finishing.value = false
        super.onDestroy()
    }
}

/**
 * The meeting text. A sentence the server never finalised is rescued from the interim at a socket
 * seam; if its final arrives late, that one final is dropped. Any other repeat ("Yes." twice) is kept.
 */
internal class Transcript {
    private val sb = StringBuilder()
    private var rescued = ""

    /** Returns the whole transcript after the add, or null when nothing was added. */
    @Synchronized
    fun add(raw: String, rescue: Boolean = false): String? {
        val t = raw.trim()
        if (t.isEmpty()) return null
        if (!rescue && t == rescued) { rescued = ""; return null }
        rescued = if (rescue) t else ""
        // The server may resend the running sentence, longer each time: replace the last paragraph.
        // shortcut: a real new sentence that starts with the whole last one is replaced too; rare, switch to server turn ids if it shows up.
        val last = sb.lastIndexOf("\n\n").let { if (it < 0) 0 else it + 2 }
        if (sb.length > last && t.length > sb.length - last && t.startsWith(sb.substring(last))) sb.setLength(last)
        else if (sb.isNotEmpty()) sb.append("\n\n")
        sb.append(t)
        return sb.toString()
    }

    @Synchronized
    override fun toString() = sb.toString()
}
