package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class SarvamTest {
    @Test
    fun partialPreviewsAndFinalCommits() {
        assertEquals("kal ki", parseSarvamEvent("""{"event":"transcript.partial","text":"kal ki"}""").interim)
        assertEquals("kal ki meeting hai.", parseSarvamEvent("""{"event":"transcript.final","text":"kal ki meeting hai."}""").finalText)
        assertEquals(LiveEvent(), parseSarvamEvent("""{"event":"vad.speech_start"}"""))
    }

    @Test
    fun chatReplyMustFinishWithStop() {
        val ok = """{"choices":[{"finish_reason":"stop","message":{"content":"```markdown\n## Summary\n- a\n```"}}]}"""
        assertEquals("## Summary\n- a", Sarvam.parseChat(ok))
        assertThrows(IOException::class.java) {
            Sarvam.parseChat("""{"choices":[{"finish_reason":"length","message":{"content":"cut"}}]}""")
        }
        assertThrows(IOException::class.java) {
            Sarvam.parseChat("""{"choices":[{"finish_reason":"stop","message":{"content":null}}]}""")
        }
    }
}
