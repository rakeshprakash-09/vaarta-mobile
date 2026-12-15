package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Test

/** Home screen sections: grouped by group, unknown groups kept, blank group last as Uncategorized. */
class GroupSectionsTest {
    private fun m(id: String, group: String) = Meeting(
        id = id, title = id, createdAt = 0L, durationSec = 0,
        lang = "unknown", transcript = "", summary = "", group = group,
    )

    @Test
    fun `groups in list order, uncategorized last`() {
        val meetings = listOf(m("a", "Standup"), m("b", ""), m("c", "Client"), m("d", "Standup"))
        val sections = groupSections(meetings, listOf("Standup", "Client", "Empty"))

        assertEquals(listOf("Standup", "Client", ""), sections.map { it.first })
        assertEquals(2, sections[0].second.size)
        assertEquals(listOf("b"), sections[2].second.map { it.id })
    }

    @Test
    fun `group value missing from the list still gets a section`() {
        val sections = groupSections(listOf(m("a", "Ghost")), listOf("Standup"))
        assertEquals(listOf("Ghost"), sections.map { it.first })
    }

    @Test
    fun `no uncategorized section when every recording has a group`() {
        val sections = groupSections(listOf(m("a", "Standup")), listOf("Standup"))
        assertEquals(listOf("Standup"), sections.map { it.first })
    }
}
