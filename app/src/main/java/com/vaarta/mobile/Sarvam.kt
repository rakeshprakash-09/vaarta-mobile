package com.vaarta.mobile

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Base64
import java.util.concurrent.TimeUnit

/**
 * Sarvam AI: `saaras:v4` streams the transcript over the realtime WebSocket,
 * `sarvam-105b` / `sarvam-105b-conversations` write the summary through chat completions.
 */
object Sarvam {
    private const val WS = "wss://api.sarvam.ai/speech-to-text-realtime/ws"
    private const val CHAT = "https://api.sarvam.ai/v2/chat/completions"

    class Live(
        key: String,
        model: String,
        private val onInterim: (String) -> Unit,
        private val onFinal: (String) -> Unit,
    ) : SttSession {
        private val ready = CompletableDeferred<Unit>()
        override val closed = CompletableDeferred<Unit>()
        override val goAway = false     // Sarvam sends no warning; the service rotates on its own timer

        private val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .build()
        private lateinit var ws: WebSocket
        // The picked language is ignored: Sarvam detects it (language_code is required, so send "auto").
        // codemix keeps English words in Latin script inside Hindi speech.
        private val request = Request.Builder()
            .url(
                "$WS?language_code=auto&model=${URLEncoder.encode(model, "UTF-8")}" +
                    "&encoding=linear16&sample_rate=16000&mode=codemix&stream_type=balanced"
            )
            .header("Api-Subscription-Key", key)
            .build()

        override fun open() { ws = client.newWebSocket(request, listener) }

        override suspend fun awaitReady() = withTimeout(15_000) { ready.await() }

        override fun send(pcm: ByteArray): Boolean = ws.send(
            JSONObject().put("event", "audio_input").put("audio", Base64.getEncoder().encodeToString(pcm)).toString()
        )

        override fun finishStream() { runCatching { ws.send("""{"event":"end"}""") } }

        override fun close() {
            runCatching { ws.close(1000, "done") }
            client.dispatcher.executorService.shutdown()
        }

        private val listener = object : WebSocketListener() {
            // A bad key fails the handshake (403), so an accepted upgrade means the session is usable.
            override fun onOpen(webSocket: WebSocket, response: Response) { ready.complete(Unit) }

            override fun onMessage(webSocket: WebSocket, text: String) = handle(text)
            override fun onMessage(webSocket: WebSocket, bytes: ByteString) = handle(bytes.utf8())

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                val why = if (response != null) "HTTP ${response.code}" else t.message
                if (!ready.isCompleted) ready.completeExceptionally(IOException("live: $why"))
                closed.complete(Unit)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                closed.complete(Unit)
                webSocket.close(1000, null)
            }

            private fun handle(text: String) {
                val e = parseSarvamEvent(text)
                if (e.interim.isNotEmpty()) onInterim(e.interim)
                if (e.finalText.isNotEmpty()) onFinal(e.finalText)
            }
        }
    }

    // The cap includes reasoning tokens. The conversations model has a 32K context, the others 128K to 1M.
    private fun maxOut(model: String) = if (model.endsWith("-conversations")) 16_384 else 32_768
    private fun translateChunk(model: String) = if (model.endsWith("-conversations")) 12_000 else 30_000

    fun summarize(key: String, model: String, transcript: String, english: Boolean = false): String =
        Gemini.checkSummary(generate(key, model, Gemini.summaryPrompt(english), Gemini.wrap(transcript)))

    fun toEnglish(key: String, model: String, transcript: String): String =
        Gemini.chunks(transcript, translateChunk(model)).joinToString("\n\n") { Gemini.checkTranslation(it, generate(key, model, Gemini.TRANSLATE_PROMPT, Gemini.wrap(it))) }

    private fun generate(key: String, model: String, system: String, input: String): String =
        try { generateOnce(key, model, system, input) } catch (e: IOException) { generateOnce(key, model, system, input) }

    private fun generateOnce(key: String, model: String, system: String, input: String): String {
        val body = JSONObject().apply {
            put("model", model)
            put("messages", JSONArray()
                .put(JSONObject().put("role", "system").put("content", system))
                .put(JSONObject().put("role", "user").put("content", input)))
            put("temperature", 0.2)
            put("max_tokens", maxOut(model))
            put("reasoning_effort", "low")   // "low" is valid on every v2 model; "none" is not on sarvam-105b
        }.toString().toByteArray()

        val conn = (URL(CHAT).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Authorization", "Bearer $key")
            setRequestProperty("api-subscription-key", key)
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Content-Length", body.size.toString())
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 300_000
        }
        conn.outputStream.use { it.write(body) }
        val code = conn.responseCode
        val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
            .bufferedReader().use { it.readText() }
        if (code !in 200..299) throw IOException("LLM $code: ${text.take(200)}")
        return parseChat(text)
    }

    /** A reply cut short would silently replace the transcript; fail instead. */
    internal fun parseChat(text: String): String {
        val choice = JSONObject(text).getJSONArray("choices").getJSONObject(0)
        val why = choice.optString("finish_reason")
        if (why != "stop") throw IOException("LLM stopped early: ${why.ifEmpty { "no reason" }}")
        val out = choice.getJSONObject("message").optString("content")
        if (out.isBlank()) throw IOException("LLM returned empty content")
        return out.trim().replace("```markdown", "").replace("```", "").trim()
    }
}

/** One realtime frame, flattened. `transcript.partial` previews; `transcript.final` is committed. */
internal fun parseSarvamEvent(text: String): LiveEvent {
    val j = JSONObject(text)
    return when (j.optString("event")) {
        "transcript.partial" -> LiveEvent(interim = j.optString("text"))
        "transcript.final" -> LiveEvent(finalText = j.optString("text"))
        else -> LiveEvent()
    }
}
