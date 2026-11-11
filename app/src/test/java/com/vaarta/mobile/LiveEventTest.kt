package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The live socket is the money path: a misread frame = transcript that never grows. */
class LiveEventTest {
    @Test
    fun setupCompleteUnblocksTheSocket() {
        assertTrue(parseLiveEvent("""{"setupComplete":{}}""").setupDone)
    }

    @Test
    fun interimIsAPreviewAndFinalIsCommitted() {
        val interim = parseLiveEvent(
            """{"serverContent":{"interimInputTranscription":{"text":"kal ki meeting"}}}"""
        )
        assertEquals("kal ki meeting", interim.interim)
        assertEquals("", interim.finalText)

        val final = parseLiveEvent(
            """{"serverContent":{"inputTranscription":{"text":"kal ki meeting hai."}}}"""
        )
        assertEquals("", final.interim)
        assertEquals("kal ki meeting hai.", final.finalText)
    }

    @Test
    fun framesWithoutSpeechStayEmpty() {
        for (frame in listOf(
            """{"serverContent":{}}""",
            """{"serverContent":{"turnComplete":true}}""",
            """{"usageMetadata":{}}""",
        )) {
            val e = parseLiveEvent(frame)
            assertFalse(e.setupDone)
            assertEquals("", e.interim)
            assertEquals("", e.finalText)
        }
    }

    @Test
    fun aGoAwayWarningIsReadNotIgnored() {   // ignoring it means the socket dies mid-sentence
        val e = parseLiveEvent("""{"goAway":{"timeLeft":"5s"}}""")
        assertTrue(e.goAway)
        assertEquals("", e.finalText)
    }
}
