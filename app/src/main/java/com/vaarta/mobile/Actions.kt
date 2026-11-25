package com.vaarta.mobile

/** Bullet lines under the `## <heading>` sections of a summary. Topic lines (`# x`) are skipped, so topics merge. */
private fun bullets(summary: String, heading: String): List<String> {
    var on = false
    return summary.lines().mapNotNull { raw ->
        val l = raw.trim()
        when {
            l.startsWith("## ") -> { on = l.drop(3).trim().startsWith(heading, ignoreCase = true); null }
            on && l.startsWith("- ") -> l.drop(2).trim().ifEmpty { null }
            else -> null
        }
    }
}

internal fun actionItems(summary: String) = bullets(summary, "Action items")
internal fun openPoints(summary: String) = bullets(summary, "Open points")

/** The meetings linked back from [startId] through `prev`, nearest first. A missing meeting or a loop ends the chain. */
internal fun prevChain(meetings: List<Meeting>, startId: String): List<Meeting> {
    val by = meetings.associateBy { it.id }
    val out = mutableListOf<Meeting>()
    var id = startId
    while (id.isNotEmpty() && out.none { it.id == id }) { out += by[id] ?: break; id = out.last().prev }
    return out
}
