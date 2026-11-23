package com.vaarta.mobile

import kotlinx.coroutines.CompletableDeferred

/** The cloud providers the user can pick, per task, and the models each offers. */
object Providers {
    const val GEMINI = "gemini"
    const val SARVAM = "sarvam"

    val NAMES = listOf(GEMINI to "Google Gemini", SARVAM to "Sarvam AI")

    /** Live (streaming) speech-to-text models. */
    val STT = mapOf(
        GEMINI to listOf("gemini-3.5-transcribe-live"),
        SARVAM to listOf("saaras:v4", "saaras:v3-realtime"),
    )

    /** Summary and translation models. */
    val LLM = mapOf(
        GEMINI to listOf("gemini-3.8-flash"),
        // Token Factory serverless models only. The provisioned ones (qwen38-27b, deepseekv4-pro, kimi-k3.1-pro)
        // need per-organisation access, so a normal key gets 400/404 on them.
        SARVAM to listOf(
            "sarvam-105b", "sarvam-105b-conversations",
            "deepseekv4.1-flash-1017", "deepseekv4.1-flash-1017-interactive",
            "glm5.3-flash", "glm5.3", "gemma4",
        ),
    )

    fun name(p: String) = NAMES.firstOrNull { it.first == p }?.second ?: p
}

/** What one task needs to call a provider. */
data class Cfg(val provider: String, val model: String, val key: String)

/** One live STT socket. `open()` starts it; `awaitReady()` returns when the server has accepted it. */
interface SttSession {
    val closed: CompletableDeferred<Unit>
    /** The server warned it will hang up soon: rotate the socket now. */
    val goAway: Boolean
    fun open()
    suspend fun awaitReady()
    fun send(pcm: ByteArray): Boolean
    /** Tell the server the audio is done; it emits the last finals before closing. */
    fun finishStream()
    fun close()
}

object Stt {
    fun open(c: Cfg, lang: String, onInterim: (String) -> Unit, onFinal: (String) -> Unit): SttSession =
        if (c.provider == Providers.SARVAM) Sarvam.Live(c.key, c.model, onInterim, onFinal)
        else Gemini.Live(c.key, lang, c.model, onInterim, onFinal)
}

object Llm {
    fun summarize(c: Cfg, transcript: String, english: Boolean): String =
        if (c.provider == Providers.SARVAM) Sarvam.summarize(c.key, c.model, transcript, english)
        else Gemini.summarize(c.key, c.model, transcript, english)

    fun toEnglish(c: Cfg, transcript: String): String =
        if (c.provider == Providers.SARVAM) Sarvam.toEnglish(c.key, c.model, transcript)
        else Gemini.toEnglish(c.key, c.model, transcript)
}
