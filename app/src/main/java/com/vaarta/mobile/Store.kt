package com.vaarta.mobile

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class Meeting(
    val id: String,
    val title: String,
    val createdAt: Long,
    val durationSec: Int,
    val lang: String,
    val transcript: String,
    val summary: String,
    val group: String = "",
    /** Action-item lines the user ticked. Keyed by the line text, so a new summary clears the ticks. */
    val done: Set<String> = emptySet(),
    /** Id of the meeting picked as "previous" when this one started. Blank when none. */
    val prev: String = "",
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

    /** The items live in the meeting file, so they go with it. Meetings that followed it are linked to the one it followed. */
    @Synchronized
    fun delete(c: Context, id: String) = deleteIn(dir(c), id)

    internal fun deleteIn(d: File, id: String) {
        val file = File(d, "$id.json")
        val up = runCatching { parse(file.readText()).prev }.getOrDefault("")
        file.delete()
        d.listFiles()?.filter { it.name.endsWith(".json") }?.forEach { f ->
            val m = runCatching { parse(f.readText()) }.getOrNull() ?: return@forEach
            if (m.prev == id) writeTo(d, m.copy(prev = up))
        }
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
                put("group", m.group); put("done", org.json.JSONArray(m.done.toList())); put("prev", m.prev)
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
            j.optJSONArray("done")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() } ?: emptySet(),
            j.optString("prev"),
        )
    }

    private fun prefs(c: Context) = c.getSharedPreferences("vaarta", Context.MODE_PRIVATE)

    /** One key per provider, encrypted with a device-bound Keystore key. It never leaves the phone. */
    fun apiKey(c: Context, provider: String): String {
        val p = prefs(c)
        p.getString("key_$provider", "").orEmpty().takeIf { it.isNotEmpty() }?.let { return Secrets.open(it) }
        // Before providers existed the Gemini key sat in plain text under "api_key": seal it once.
        val old = if (provider == Providers.GEMINI) p.getString("api_key", "").orEmpty() else ""
        if (old.isNotEmpty()) { setApiKey(c, provider, old); p.edit().remove("api_key").apply() }
        return old
    }

    fun setApiKey(c: Context, provider: String, k: String) {
        val t = k.trim()
        prefs(c).edit().putString("key_$provider", if (t.isEmpty()) "" else Secrets.seal(t)).apply()
    }

    /** Provider and model per task: "stt" (live transcript) or "llm" (summary). A stale model falls back to the first. */
    fun cfg(c: Context, task: String): Cfg {
        val table = if (task == "stt") Providers.STT else Providers.LLM
        val provider = prefs(c).getString("${task}_provider", Providers.GEMINI).orEmpty()
            .takeIf { it in table } ?: Providers.GEMINI
        val models = table.getValue(provider)
        val model = prefs(c).getString("${task}_model", "").orEmpty().takeIf { it in models } ?: models.first()
        return Cfg(provider, model, apiKey(c, provider))
    }

    fun setCfg(c: Context, task: String, provider: String, model: String) =
        prefs(c).edit().putString("${task}_provider", provider).putString("${task}_model", model).apply()

    fun lang(c: Context) = prefs(c).getString("lang", "unknown").orEmpty()
    fun setLang(c: Context, l: String) = prefs(c).edit().putString("lang", l).apply()

    /** Transcript and summary language: "meeting" (as spoken) or "english". */
    fun outLang(c: Context) = prefs(c).getString("out_lang", "meeting").orEmpty()
    fun setOutLang(c: Context, v: String) = prefs(c).edit().putString("out_lang", v).apply()

    /** The one-time "going back keeps recording" tip on the recording screen. */
    fun lastGroup(c: Context) = prefs(c).getString("last_group", "").orEmpty()
    fun setLastGroup(c: Context, g: String) = prefs(c).edit().putString("last_group", g).apply()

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

/** AES-GCM with a key that lives in the Android Keystore. A sealed string is base64(iv + ciphertext). */
private object Secrets {
    private const val ALIAS = "vaarta_api_keys"

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build()
            )
        }.generateKey()
    }

    fun seal(s: String): String {
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key()) }
        return Base64.encodeToString(c.iv + c.doFinal(s.toByteArray()), Base64.NO_WRAP)
    }

    /** "" when the blob cannot be read (a restored backup has no matching Keystore key): the user re-enters it. */
    fun open(s: String): String = runCatching {
        val b = Base64.decode(s, Base64.NO_WRAP)
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, b, 0, 12)) }
        String(c.doFinal(b, 12, b.size - 12))
    }.getOrDefault("")
}
