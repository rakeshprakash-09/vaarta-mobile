package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class StoreUpdateTest {
    @get:Rule val tmp = TemporaryFolder()

    private val base = Meeting("m1", "Meeting 1", 1L, 60, "hi", "spoken text", "")

    private fun read(d: File) = Store.parse(File(d, "m1.json").readText())

    @Test fun rename_during_summary_keeps_both() {
        val d = tmp.newFolder()
        Store.writeTo(d, base)
        // The user renames and groups the meeting while the recorder still holds the old copy...
        Store.updateIn(d, "m1", null) { it.copy(title = "Budget review", group = "Work") }
        // ...then the recorder finishes its summary on the newest file.
        Store.updateIn(d, "m1", null) { it.copy(summary = "S") }
        val m = read(d)
        assertEquals("Budget review", m.title)
        assertEquals("Work", m.group)
        assertEquals("S", m.summary)
    }

    @Test fun summary_before_rename_keeps_both() {
        val d = tmp.newFolder()
        Store.writeTo(d, base)
        Store.updateIn(d, "m1", null) { it.copy(summary = "S") }
        Store.updateIn(d, "m1", null) { it.copy(title = "Budget review") }
        val m = read(d)
        assertEquals("S", m.summary)
        assertEquals("Budget review", m.title)
    }

    @Test fun missing_meeting_is_not_brought_back() {
        val d = tmp.newFolder()
        assertNull(Store.updateIn(d, "m1", null) { it.copy(summary = "S") })
        assertFalse(File(d, "m1.json").exists())
    }

    @Test fun create_is_used_only_when_the_file_is_missing() {
        val d = tmp.newFolder()
        Store.updateIn(d, "m1", base) { it.copy(transcript = "a") }
        assertEquals("a", read(d).transcript)
        Store.updateIn(d, "m1", base) { it.copy(transcript = "ab") }
        assertEquals("ab", read(d).transcript)
    }
}
