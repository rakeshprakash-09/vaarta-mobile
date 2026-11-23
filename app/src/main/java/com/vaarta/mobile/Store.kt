package com.vaarta.mobile

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Meeting(
    val id: String,
    val title: String,
    val createdAt: Long,
    val durationSec: Int,
    val lang: String,
    val transcript: String,
    val summary: String,
    val group: String = "",
)

/** One JSON file per meeting in filesDir/meetings. No DB, no deps. */
object Store {
    private fun dir(c: Context) = File(c.filesDir, "meetings").apply { mkdirs() }

    fun list(c: Context): List<Meeting> =
        dir(c).listFiles()?.filter { it.name.endsWith(".json") }
            ?.mapNotNull { f -> runCatching { parse(f.readText()) }.getOrNull() }
            ?.sortedByDescending { it.createdAt } ?: emptyList()

    fun get(c: Context, id: String) = runCatching { parse(File(dir(c), "$id.json").readText()) }.getOrNull()

    // The socket thread saves a final while the UI saves an edit; one writer at a time or the file loses a record.
    @Synchronized
    fun save(c: Context, m: Meeting) = writeTo(dir(c), m)

    /**
     * Change one meeting on disk: read the newest file, apply [change], write it back, all under one lock.
     * Every writer that holds an older copy (the recorder while it summarises, the detail screen while
     * the user renames) must use this. Saving the whole old copy would put the old title, group or
     * summary back. If the meeting is gone, [create] is saved when given; otherwise nothing is written
     * and null comes back, so a deleted meeting does not return.
     */
    @Synchronized
    fun update(c: Context, id: String, create: Meeting? = null, change: (Meeting) -> Meeting): Meeting? =
        updateIn(dir(c), id, create, change)

    @Synchronized
    fun delete(c: Context, id: String) {
        File(dir(c), "$id.json").delete()
    }

    internal fun updateIn(d: File, id: String, create: Meeting?, change: (Meeting) -> Meeting): Meeting? {
        val file = File(d, "$id.json")
        val now = runCatching { parse(file.readText()) }.getOrNull() ?: create ?: return null
        val next = change(now).copy(id = id)
        writeTo(d, next)
        return next
    }

    internal fun writeTo(d: File, m: Meeting) {
        // Write a temp file, then rename: a kill mid-write leaves the old file, never a broken one.
        val tmp = File(d, "${m.id}.json.tmp")
        tmp.writeText(
            JSONObject().apply {
                put("id", m.id); put("title", m.title); put("createdAt", m.createdAt)
                put("durationSec", m.durationSec); put("lang", m.lang)
                put("transcript", m.transcript); put("summary", m.summary)
                put("group", m.group)
            }.toString()
        )
        if (!tmp.renameTo(File(d, "${m.id}.json"))) throw java.io.IOException("save failed: ${m.id}")
    }

    internal fun parse(s: String): Meeting {
        val j = JSONObject(s)
        return Meeting(
            j.optString("id"),
            j.optString("title").ifBlank { "Meeting" },
            j.optLong("createdAt"),
            j.optInt("durationSec"),
            j.optString("lang"),
            j.optString("transcript"),
            j.optString("summary"),
            j.optString("group"),
        )
    }

    private fun prefs(c: Context) = c.getSharedPreferences("vaarta", Context.MODE_PRIVATE)

    fun apiKey(c: Context) = prefs(c).getString("api_key", "").orEmpty()
    fun setApiKey(c: Context, k: String) = prefs(c).edit().putString("api_key", k.trim()).apply()

    fun lang(c: Context) = prefs(c).getString("lang", "unknown").orEmpty()
    fun setLang(c: Context, l: String) = prefs(c).edit().putString("lang", l).apply()

    /** Transcript and summary language: "meeting" (as spoken) or "english". */
    fun outLang(c: Context) = prefs(c).getString("out_lang", "meeting").orEmpty()
    fun setOutLang(c: Context, v: String) = prefs(c).edit().putString("out_lang", v).apply()

    /** The one-time "going back keeps recording" tip on the recording screen. */
    fun backTipSeen(c: Context) = prefs(c).getBoolean("back_tip_seen", false)
    fun setBackTipSeen(c: Context) = prefs(c).edit().putBoolean("back_tip_seen", true).apply()

    /** "system", "light" or "dark". */
    fun theme(c: Context) = prefs(c).getString("theme", "system").orEmpty()
    fun setTheme(c: Context, t: String) = prefs(c).edit().putString("theme", t).apply()

    /* ── groups ──
     * A group is a name on a meeting. The list is kept separate so a group can exist before it has
     * recordings, and so renaming one does not have to walk every file from the UI. */

    fun groups(c: Context): List<String> = runCatching {
        val a = JSONArray(prefs(c).getString("groups", "[]"))
        (0 until a.length()).map { a.getString(it) }
    }.getOrDefault(emptyList())

    @Synchronized
    fun setGroups(c: Context, g: List<String>) {
        val clean = g.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        prefs(c).edit().putString("groups", JSONArray(clean).toString()).apply()
    }

    @Synchronized
    fun addGroup(c: Context, name: String) {
        if (name.isNotBlank()) setGroups(c, groups(c) + name.trim())
    }

    /** Keeping the old name as well would leave an empty group behind that no recording can reach. */
    @Synchronized
    fun renameGroup(c: Context, from: String, to: String) {
        val t = to.trim()
        if (t.isEmpty() || t == from) return
        setGroups(c, groups(c).map { if (it == from) t else it })
        list(c).filter { it.group == from }.forEach { m -> update(c, m.id) { if (it.group == from) it.copy(group = t) else it } }
    }

    @Synchronized
    fun deleteGroup(c: Context, name: String) {
        setGroups(c, groups(c) - name)
        list(c).filter { it.group == name }.forEach { m -> update(c, m.id) { if (it.group == name) it.copy(group = "") else it } }
    }
}
