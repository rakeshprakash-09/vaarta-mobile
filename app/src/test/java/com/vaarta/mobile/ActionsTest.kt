package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Test

class ActionsTest {
    private val s = "# A\n## Summary\n- gist\n## Action items\n- [Ravi] Send deck (by Fri).\n- [Unassigned] Book room\n## Open points\n- Budget?\n# B\n## Action items\n- [Mina] Call vendor\n"

    @Test fun `items merge across topics`() =
        assertEquals(listOf("[Ravi] Send deck (by Fri).", "[Unassigned] Book room", "[Mina] Call vendor"), actionItems(s))

    @Test fun `open points and empty summary`() {
        assertEquals(listOf("Budget?"), openPoints(s))
        assertEquals(emptyList<String>(), actionItems(""))
    }

    @Test fun `done set survives a save and load`() {
        val m = Meeting("i", "t", 0L, 0, "", "", s, "", setOf("[Mina] Call vendor"))
        val back = Store.parse(org.json.JSONObject().apply {
            put("id", "i"); put("prev", "p1"); put("done", org.json.JSONArray(m.done.toList()))
        }.toString())
        assertEquals(m.done, back.done)
        assertEquals("p1", back.prev)
    }

    @Test fun `chain follows prev, stops at a gap or a loop`() {
        fun m(id: String, prev: String) = Meeting(id, id, 0L, 0, "", "", "", "", emptySet(), prev)
        val all = listOf(m("c", "b"), m("b", "a"), m("a", "c"))
        assertEquals(listOf("b", "a", "c"), prevChain(all, "b").map { it.id })
        assertEquals(emptyList<String>(), prevChain(all, "gone").map { it.id })
    }

    @Test fun `delete relinks the next meeting to the one before`() {
        val d = java.nio.file.Files.createTempDirectory("m").toFile()
        fun m(id: String, prev: String) = Meeting(id, id, 0L, 0, "", "", "", "", emptySet(), prev)
        listOf(m("a", ""), m("b", "a"), m("c", "b")).forEach { Store.writeTo(d, it) }
        Store.deleteIn(d, "b")
        assertEquals(false, java.io.File(d, "b.json").exists())
        assertEquals("a", Store.parse(java.io.File(d, "c.json").readText()).prev)
    }
}
