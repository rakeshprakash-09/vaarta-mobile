package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChunksTest {
    @Test fun shortTextIsOnePart() {
        assertEquals(listOf("a\n\nb"), Gemini.chunks("a\n\nb", 100))
    }

    @Test fun splitsAtParagraphsAndKeepsAllText() {
        val text = List(50) { "para $it ".repeat(20).trim() }.joinToString("\n\n")
        val parts = Gemini.chunks(text, 1_000)
        assertTrue(parts.size > 1)
        assertTrue(parts.all { it.length <= 1_000 })
        assertEquals(text, parts.joinToString("\n\n"))
    }

    @Test fun longParagraphIsCutHard() {
        val parts = Gemini.chunks("x".repeat(25), 10)
        assertEquals(listOf(10, 10, 5), parts.map { it.length })
    }
}
