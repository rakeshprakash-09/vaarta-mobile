package com.vaarta.mobile

import org.junit.Assert.assertTrue
import org.junit.Test

/** The English switch is silent when broken, so pin both language lines and the section names. */
class SummaryPromptTest {
    @Test
    fun english_switch_changes_the_language_line() {
        assertTrue(Gemini.summaryPrompt(true).startsWith("Reply in English"))
        assertTrue(Gemini.summaryPrompt(false).startsWith("Reply in the same language"))
    }

    @Test
    fun prompt_names_the_three_sections() {
        val p = Gemini.summaryPrompt(false)
        listOf("## Summary", "## Action items", "## Open points").forEach { assertTrue(it, p.contains(it)) }
    }
}
