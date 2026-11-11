package com.vaarta.mobile

import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import kotlin.math.min

/** 100 ms of 16 kHz mono PCM16: one block, one socket frame. */
internal const val AUDIO_BLOCK = 3_200

/**
 * Raw 16 kHz PCM for one meeting, on disk. Recording never depends on the network:
 * the socket sends from the file, and a drop becomes a pause instead of a hole —
 * on reconnect the sender replays from [sent][RecorderService] and moves on.
 *
 * Written by the capture coroutine, read by the sender coroutine, hence two handles.
 */
internal class Spool(val file: File) {
    private val out = FileOutputStream(file, false)
    private var reader: RandomAccessFile? = null

    /** Bytes on disk. Only ever grows while recording. */
    @Volatile var written = 0L
        private set

    fun write(pcm: ByteArray, len: Int) {
        out.write(pcm, 0, len)          // unbuffered, so the reader sees it immediately
        written += len
    }

    /** Up to [len] bytes starting at [from]; null when everything written has been sent. */
    fun read(from: Long, len: Int): ByteArray? {
        if (from >= written) return null
        val r = reader ?: RandomAccessFile(file, "r").also { reader = it }
        r.seek(from)
        val n = min(len.toLong(), written - from).toInt()
        return ByteArray(n).also { r.readFully(it) }
    }

    fun close() {
        runCatching { out.close() }
        runCatching { reader?.close() }
    }

    fun delete() {
        close()
        file.delete()
    }
}

/**
 * Pushes every byte on disk the socket has not accepted yet, in order, and returns the new offset.
 * The offset moves only after a successful send, so a socket that dies mid-frame re-sends that
 * block instead of skipping it — this is the seam where sentences used to go missing.
 */
internal suspend fun Spool.drain(from: Long, send: (ByteArray) -> Boolean, pace: Long = 25L): Long {
    var at = from
    while (true) {
        val backlog = written - at
        if (backlog <= 0) return at
        val chunk = read(at, AUDIO_BLOCK) ?: return at
        if (!send(chunk)) return at
        at += chunk.size
        if (backlog > 40L * AUDIO_BLOCK && pace > 0) delay(pace)   // ~4 s behind: catch up at 4x real time
    }
}
