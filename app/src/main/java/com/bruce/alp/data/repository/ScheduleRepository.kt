package com.bruce.alp.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.bruce.alp.data.model.MessageStyle
import com.bruce.alp.data.model.ReminderSettings
import com.bruce.alp.data.model.ScheduleExercise
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.remote.RemoteSync
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * Jadwal, pengaturan pengingat, dan riwayat sesi selesai disimpan di
 * SharedPreferences (JSON). Ini WAJIB permanen: alarm bisa berbunyi saat
 * aplikasi sudah ditutup, dan saat itu receiver membaca data dari sini.
 * [init] dipanggil di AlpApp.onCreate (sebelum Activity maupun receiver jalan).
 */
object ScheduleRepository {

    private const val PREFS = "workout_schedule"
    private const val KEY_SCHEDULES = "schedules"
    private const val KEY_COMPLETIONS = "completions"
    private const val KEY_BEFORE = "before_enabled"
    private const val KEY_START = "start_enabled"
    private const val KEY_MISSED = "missed_enabled"
    private const val KEY_STYLE = "message_style"
    private const val MAX_COMPLETIONS = 100

    // Jadwal contoh, dipakai hanya saat aplikasi pertama kali dibuka.
    private val defaultSchedules = listOf(
        WorkoutSchedule(
            id = "1",
            name = "Push Day (Chest, Shoulders, Triceps)",
            days = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
            time = LocalTime.of(18, 0),
            exercises = listOf(
                ScheduleExercise("Bench Press", 4, 8),
                ScheduleExercise("Overhead Press", 3, 10),
                ScheduleExercise("Tricep Pushdown", 3, 12),
            ),
            isActive = true,
            reminderEnabled = true,
        ),
        WorkoutSchedule(
            id = "2",
            name = "Pull Day (Back, Biceps)",
            days = setOf(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY),
            time = LocalTime.of(18, 0),
            exercises = listOf(
                ScheduleExercise("Deadlift", 3, 5),
                ScheduleExercise("Lat Pulldown", 4, 10),
                ScheduleExercise("Barbell Curl", 3, 12),
            ),
            isActive = true,
            reminderEnabled = true,
        ),
        WorkoutSchedule(
            id = "3",
            name = "Leg Day",
            days = setOf(DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY),
            time = LocalTime.of(17, 30),
            exercises = listOf(
                ScheduleExercise("Squat", 4, 8),
                ScheduleExercise("Leg Press", 3, 12),
                ScheduleExercise("Calf Raise", 4, 15),
            ),
            isActive = true,
            reminderEnabled = true,
        ),
    )

    private var prefs: SharedPreferences? = null

    private val _schedules = MutableStateFlow(defaultSchedules)
    val schedules: StateFlow<List<WorkoutSchedule>> = _schedules.asStateFlow()

    private val _settings = MutableStateFlow(ReminderSettings())
    val settings: StateFlow<ReminderSettings> = _settings.asStateFlow()

    @Synchronized
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p

        val stored = p.getString(KEY_SCHEDULES, null)
        _schedules.value = stored
            ?.let { runCatching { parseSchedules(it) }.getOrNull() }
            ?: defaultSchedules
        if (stored == null) persistSchedules()

        _settings.value = ReminderSettings(
            beforeWorkoutEnabled = p.getBoolean(KEY_BEFORE, true),
            startWorkoutEnabled = p.getBoolean(KEY_START, true),
            missedWorkoutEnabled = p.getBoolean(KEY_MISSED, true),
            messageStyle = MessageStyle.entries
                .firstOrNull { it.name == p.getString(KEY_STYLE, null) }
                ?: MessageStyle.SANTAI,
        )
    }

    fun findSchedule(id: String): WorkoutSchedule? =
        _schedules.value.find { it.id == id }

    /**
     * Mengganti seluruh jadwal dengan data dari server (atau mengosongkan saat login/logout akun lain).
     * Tidak mengirim apa pun balik ke server.
     */
    fun replaceAll(list: List<WorkoutSchedule>) {
        _schedules.value = list
        persistSchedules()
    }

    fun setActive(id: String, active: Boolean) {
        _schedules.update { list ->
            list.map {
                if (it.id == id) it.copy(isActive = active, updatedAtMillis = System.currentTimeMillis()) else it
            }
        }
        persistSchedules()
        RemoteSync.pushActive(id, active)
    }

    fun save(schedule: WorkoutSchedule) {
        val stamped = schedule.copy(updatedAtMillis = System.currentTimeMillis())
        _schedules.update { list ->
            if (list.any { it.id == schedule.id }) {
                list.map { if (it.id == schedule.id) stamped else it }
            } else {
                list + stamped
            }
        }
        persistSchedules()
        RemoteSync.pushSchedule(stamped)
    }

    fun delete(id: String) {
        _schedules.update { list -> list.filter { id != it.id } }
        persistSchedules()
        RemoteSync.deleteSchedule(id)
    }

    fun updateSettings(newSettings: ReminderSettings) {
        _settings.value = newSettings
        prefs?.edit {
            putBoolean(KEY_BEFORE, newSettings.beforeWorkoutEnabled)
            putBoolean(KEY_START, newSettings.startWorkoutEnabled)
            putBoolean(KEY_MISSED, newSettings.missedWorkoutEnabled)
            putString(KEY_STYLE, newSettings.messageStyle.name)
        }
    }

    /** Dipanggil saat user menyelesaikan sesi latihan (lihat WorkoutSessionViewModel). */
    fun markWorkoutCompleted(atMillis: Long = System.currentTimeMillis()) {
        val updated = (completions() + atMillis).takeLast(MAX_COMPLETIONS)
        prefs?.edit { putString(KEY_COMPLETIONS, JSONArray(updated).toString()) }
    }

    fun hasCompletionBetween(startMillis: Long, endMillis: Long): Boolean =
        completions().any { it in startMillis..endMillis }

    private fun completions(): List<Long> {
        val raw = prefs?.getString(KEY_COMPLETIONS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { array.getLong(it) }
        }.getOrDefault(emptyList())
    }

    private fun persistSchedules() {
        val array = JSONArray()
        _schedules.value.forEach { array.put(it.toJson()) }
        prefs?.edit { putString(KEY_SCHEDULES, array.toString()) }
    }

    private fun parseSchedules(raw: String): List<WorkoutSchedule> {
        val array = JSONArray(raw)
        return List(array.length()) { array.getJSONObject(it).toSchedule() }
    }

    private fun WorkoutSchedule.toJson(): JSONObject {
        val exerciseArray = JSONArray()
        exercises.forEach {
            val item = JSONObject().put("name", it.name).put("sets", it.sets).put("reps", it.reps)
            it.exerciseId?.let { id -> item.put("exerciseId", id) }
            exerciseArray.put(item)
        }
        return JSONObject()
            .put("id", id)
            .put("name", name)
            .put("days", JSONArray(days.sorted().map { it.value }))
            .put("time", time.toString())
            .put("exercises", exerciseArray)
            .put("active", isActive)
            .put("reminder", reminderEnabled)
            .put("updatedAt", updatedAtMillis)
    }

    private fun JSONObject.toSchedule(): WorkoutSchedule {
        val dayArray = getJSONArray("days")
        val exerciseArray = getJSONArray("exercises")
        return WorkoutSchedule(
            id = getString("id"),
            name = getString("name"),
            days = List(dayArray.length()) { DayOfWeek.of(dayArray.getInt(it)) }.toSet(),
            time = LocalTime.parse(getString("time")),
            exercises = List(exerciseArray.length()) {
                val item = exerciseArray.getJSONObject(it)
                ScheduleExercise(
                    name = item.getString("name"),
                    sets = item.getInt("sets"),
                    reps = item.getInt("reps"),
                    exerciseId = item.optString("exerciseId", "").takeIf { id -> id.isNotEmpty() },
                )
            },
            isActive = getBoolean("active"),
            reminderEnabled = getBoolean("reminder"),
            updatedAtMillis = getLong("updatedAt"),
        )
    }
}
