package com.vaarta.mobile

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Two share sheets, two different payloads: the summary never carries the transcript. */
class ShareTextTest {
    private val m = Meeting(
        id = "1", title = "Q3 review", createdAt = 1_700_000_000_000L, durationSec = 1804, lang = "hi-IN",
        transcript = "TRANSCRIPT LINE ONE\n\nTRANSCRIPT LINE TWO",
        summary = "## Summary\n- Revenue up\n\n## Action items\n- [Rakesh] send deck (Fri)\n\n## Open points\n- Headcount",
    )

    @Test
    fun summary_share_carries_the_three_sections_and_no_transcript() {
        val s = summaryText(m)
        assertTrue(s.contains("Revenue up"))
        assertTrue(s.contains("send deck"))
        assertTrue(s.contains("Headcount"))
        assertFalse(s.contains("TRANSCRIPT LINE ONE"))
    }

    @Test
    fun transcript_share_carries_the_transcript_and_no_summary() {
        val t = transcriptText(m)
        assertTrue(t.contains("TRANSCRIPT LINE TWO"))
        assertFalse(t.contains("Revenue up"))
    }
}
