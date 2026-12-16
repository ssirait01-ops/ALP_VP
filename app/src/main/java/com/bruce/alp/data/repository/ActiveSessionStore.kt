package com.bruce.alp.data.repository

import android.content.Context
import androidx.core.content.edit
import org.json.JSONObject

/** Foto sesi yang sedang berjalan, supaya sesi bisa dilanjutkan bila proses aplikasi dimatikan sistem. */
data class SavedSession(
    /** ID jadwal, atau [ActiveSessionStore.DEMO_KEY] untuk sesi demo. */
    val scheduleKey: String,
    val startMillis: Long,
    val restSeconds: Int,
    /** Jumlah set selesai per gerakan (kunci = SessionExercise.key). */
    val completed: Map<String, Int>,
    /** Waktu istirahat berakhir (epoch ms); 0 = sedang tidak istirahat. */
    val restEndMillis: Long,
    val restTotalSeconds: Int,
)

object ActiveSessionStore {

    const val DEMO_KEY = "demo"

    private const val PREFS = "active_session"
    private const val KEY_SESSION = "session"

    // Sesi yang lebih tua dari ini dianggap ditinggalkan dan tidak dilanjutkan.
    private const val MAX_AGE_MS = 6L * 60L * 60L * 1000L

    fun save(context: Context, session: SavedSession) {
        val completed = JSONObject()
        session.completed.forEach { (key, sets) -> completed.put(key, sets) }
        val json = JSONObject()
            .put("scheduleKey", session.scheduleKey)
            .put("startMillis", session.startMillis)
            .put("restSeconds", session.restSeconds)
            .put("completed", completed)
            .put("restEndMillis", session.restEndMillis)
            .put("restTotalSeconds", session.restTotalSeconds)
        prefs(context).edit { putString(KEY_SESSION, json.toString()) }
    }

    /** Mengembalikan sesi tersimpan untuk [scheduleKey], atau null kalau tidak ada / sudah basi. */
    fun load(context: Context, scheduleKey: String): SavedSession? {
        val raw = prefs(context).getString(KEY_SESSION, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            val completedJson = json.getJSONObject("completed")
            val completed = buildMap {
                completedJson.keys().forEach { key -> put(key, completedJson.getInt(key)) }
            }
            SavedSession(
                scheduleKey = json.getString("scheduleKey"),
                startMillis = json.getLong("startMillis"),
                restSeconds = json.getInt("restSeconds"),
                completed = completed,
                restEndMillis = json.getLong("restEndMillis"),
                restTotalSeconds = json.getInt("restTotalSeconds"),
            )
        }.getOrNull()
            ?.takeIf { it.scheduleKey == scheduleKey }
            ?.takeIf { System.currentTimeMillis() - it.startMillis <= MAX_AGE_MS }
    }

    fun clear(context: Context) {
        prefs(context).edit { remove(KEY_SESSION) }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
