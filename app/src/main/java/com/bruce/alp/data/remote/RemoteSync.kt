package com.bruce.alp.data.remote

import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.data.model.PointEntry
import com.bruce.alp.data.model.PointReason
import com.bruce.alp.data.model.ScheduleExercise
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.AuthRepository
import com.bruce.alp.data.repository.DummyProgressRepository
import com.bruce.alp.data.repository.DummyUserRepository
import com.bruce.alp.data.repository.ScheduleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Jembatan antara repository lokal (yang dibaca semua layar) dan backend.
 *
 * Layar tidak tahu soal jaringan: setelah login, data server dimasukkan ke repository lokal,
 * dan setiap perubahan lokal (jadwal, sesi selesai) dikirim ke server di latar belakang.
 * Kalau server mati, aplikasi tetap jalan dengan data lokal; kegagalan kirim diabaikan
 * (akan tersinkron lagi saat login berikutnya).
 */
object RemoteSync {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    private fun loggedIn(): Boolean = TokenStore.get() != null

    // ---------- Setelah login ----------

    /** Tarik semua data akun dari server ke repository lokal. Dipanggil sekali setelah login. */
    suspend fun onLoggedIn() {
        runCatching { pullSchedules() }
        runCatching { refreshStats() }
        runCatching { refreshProfile() }
    }

    /** Server berisi jadwal -> dipakai. Server kosong -> jadwal di HP dikirim ke server. */
    private suspend fun pullSchedules() {
        val json = ApiClient.request("GET", "schedules") ?: return
        val array = json.optJSONArray("schedules") ?: JSONArray()
        if (array.length() > 0) {
            val remote = List(array.length()) { parseSchedule(array.getJSONObject(it)) }
            ScheduleRepository.replaceAll(remote)
        } else {
            ScheduleRepository.schedules.value.forEach { runCatching { putSchedule(it) } }
        }
    }

    /** Riwayat latihan + poin dari server menggantikan data dummy di Progres, Kalender, dan Poin. */
    suspend fun refreshStats() {
        val workoutsJson = ApiClient.request("GET", "workouts?limit=500") ?: return
        val pointsJson = ApiClient.request("GET", "stats/points?limit=1000") ?: return

        val workoutArray = workoutsJson.optJSONArray("workouts") ?: JSONArray()
        val workouts = List(workoutArray.length()) {
            val item = workoutArray.getJSONObject(it)
            CompletedWorkout(
                id = item.getString("id"),
                date = LocalDate.parse(item.getString("date")),
                scheduleId = if (item.isNull("scheduleId")) "" else item.optString("scheduleId"),
                name = item.optString("name"),
                durationMinutes = item.optInt("durationMinutes"),
                volumeKg = item.optInt("volumeKg"),
                pointsEarned = item.optInt("pointsEarned"),
            )
        }.sortedBy { it.date }

        val entryArray = pointsJson.optJSONArray("entries") ?: JSONArray()
        val entries = List(entryArray.length()) {
            val item = entryArray.getJSONObject(it)
            PointEntry(
                date = LocalDate.parse(item.getString("date")),
                reason = runCatching { PointReason.valueOf(item.getString("reason")) }
                    .getOrDefault(PointReason.EXTRA_WORKOUT),
                points = item.optInt("points"),
            )
        }.sortedWith(compareBy<PointEntry> { it.date }.thenBy { it.reason.ordinal })

        DummyProgressRepository.replaceAll(workouts, entries)
    }

    suspend fun refreshProfile() {
        val json = ApiClient.request("GET", "me") ?: return
        val user = json.optJSONObject("user") ?: return
        DummyUserRepository.updateCurrentUser(AuthRepository.parseUser(user))
    }

    // ---------- Perubahan lokal -> server ----------

    fun pushSchedule(schedule: WorkoutSchedule) {
        if (!loggedIn()) return
        scope.launch { runCatching { putSchedule(schedule) } }
    }

    fun pushActive(id: String, active: Boolean) {
        if (!loggedIn()) return
        scope.launch {
            runCatching {
                ApiClient.request("PATCH", "schedules/$id/active", JSONObject().put("isActive", active))
            }
        }
    }

    fun deleteSchedule(id: String) {
        if (!loggedIn()) return
        scope.launch { runCatching { ApiClient.request("DELETE", "schedules/$id") } }
    }

    /** Sesi latihan selesai: server menghitung poin & streak, lalu statistik lokal diperbarui. */
    fun submitWorkout(scheduleId: String?, name: String, elapsedSeconds: Long, completedSets: Int, totalSets: Int) {
        if (!loggedIn()) return
        scope.launch {
            runCatching {
                val body = JSONObject()
                    .put("name", name.take(80))
                    .put("durationMinutes", (elapsedSeconds / 60L).coerceIn(1L, 1440L).toInt())
                    .put("completedSets", completedSets.coerceIn(0, 1000))
                    .put("totalSets", totalSets.coerceIn(0, 1000))
                if (!scheduleId.isNullOrBlank()) body.put("scheduleId", scheduleId)
                ApiClient.request("POST", "workouts", body)
                refreshStats()
                refreshProfile()
            }
        }
    }

    // ---------- Pembantu ----------

    private suspend fun putSchedule(schedule: WorkoutSchedule) {
        val exercises = JSONArray()
        schedule.exercises.forEach {
            val item = JSONObject()
                .put("name", it.name)
                .put("sets", it.sets.coerceIn(1, 20))
                .put("reps", it.reps.coerceIn(1, 500))
            it.exerciseId?.let { id -> item.put("exerciseId", id) }
            exercises.put(item)
        }
        val body = JSONObject()
            .put("id", schedule.id)
            .put("name", schedule.name)
            .put("days", JSONArray(schedule.days.sorted().map { it.name }))
            .put("time", schedule.time.format(timeFormat))
            .put("exercises", exercises)
            .put("isActive", schedule.isActive)
            .put("reminderEnabled", schedule.reminderEnabled)
        ApiClient.request("PUT", "schedules/${schedule.id}", body)
    }

    private fun parseSchedule(json: JSONObject): WorkoutSchedule {
        val dayArray = json.optJSONArray("days") ?: JSONArray()
        val exerciseArray = json.optJSONArray("exercises") ?: JSONArray()
        return WorkoutSchedule(
            id = json.getString("id"),
            name = json.getString("name"),
            days = List(dayArray.length()) { DayOfWeek.valueOf(dayArray.getString(it)) }.toSet(),
            time = LocalTime.parse(json.getString("time")),
            exercises = List(exerciseArray.length()) {
                val item = exerciseArray.getJSONObject(it)
                ScheduleExercise(
                    name = item.getString("name"),
                    sets = item.getInt("sets"),
                    reps = item.getInt("reps"),
                    exerciseId = if (item.isNull("exerciseId")) null else item.optString("exerciseId").ifBlank { null },
                )
            },
            isActive = json.optBoolean("isActive", true),
            reminderEnabled = json.optBoolean("reminderEnabled", true),
            updatedAtMillis = json.optLong("updatedAtMillis", System.currentTimeMillis()),
        )
    }
}
