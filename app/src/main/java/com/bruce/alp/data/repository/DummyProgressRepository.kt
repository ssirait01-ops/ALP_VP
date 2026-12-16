package com.bruce.alp.data.repository

import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.data.model.PointEntry
import com.bruce.alp.data.model.PointReason
import com.bruce.alp.data.model.StreakInfo
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.domain.StreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Sumber data dummy untuk Progres, Kalender, dan Poin & Streak.
 *
 * Riwayat latihan dibangkitkan dari hari-hari di [ScheduleRepository] supaya
 * kalender dan jadwal selalu konsisten. Semua data hanya di memori; nanti
 * tinggal ganti isi StateFlow dengan API asli.
 */
object DummyProgressRepository {

    private val seedDate: LocalDate = LocalDate.now()
    private val seedSchedules: List<WorkoutSchedule> =
        ScheduleRepository.schedules.value.filter { it.isActive }
    private val seedScheduledDays: Set<DayOfWeek> =
        seedSchedules.flatMapTo(mutableSetOf()) { it.days }

    private val seededWorkouts: List<CompletedWorkout> =
        buildWorkouts(seedDate, seedSchedules)

    private val _completedWorkouts = MutableStateFlow(seededWorkouts)
    val completedWorkouts: StateFlow<List<CompletedWorkout>> = _completedWorkouts.asStateFlow()

    private val _pointEntries = MutableStateFlow(
        buildPointEntries(seededWorkouts, seedScheduledDays, seedDate),
    )
    val pointEntries: StateFlow<List<PointEntry>> = _pointEntries.asStateFlow()

    private val _streakInfo = MutableStateFlow(
        StreakCalculator.streakInfo(seededWorkouts, seedScheduledDays, seedDate),
    )
    val streakInfo: StateFlow<StreakInfo> = _streakInfo.asStateFlow()

    fun totalPoints(): Int = _pointEntries.value.sumOf { it.points }

    /**
     * Mengganti data dummy dengan riwayat asli dari server (lihat RemoteSync.refreshStats).
     * Streak dihitung ulang dengan kalkulator yang sama dari jadwal aktif.
     */
    fun replaceAll(workouts: List<CompletedWorkout>, entries: List<PointEntry>) {
        val scheduledDays = ScheduleRepository.schedules.value
            .filter { it.isActive }
            .flatMapTo(mutableSetOf()) { it.days }
        _completedWorkouts.value = workouts
        _pointEntries.value = entries
        _streakInfo.value = StreakCalculator.streakInfo(workouts, scheduledDays, LocalDate.now())
    }

    /**
     * 12 minggu terakhir, mengikuti hari efektif di jadwal. Sebagian sesi
     * sengaja dilewatkan, sementara 7 hari terakhir selalu selesai supaya
     * demo streak terlihat hidup.
     */
    private fun buildWorkouts(
        today: LocalDate,
        schedules: List<WorkoutSchedule>,
    ): List<CompletedWorkout> {
        val start = today.minusWeeks(12)
        val result = mutableListOf<CompletedWorkout>()
        var date = start
        var index = 0

        while (!date.isAfter(today)) {
            val daySchedules = schedules.filter { date.dayOfWeek in it.days }
            if (daySchedules.isNotEmpty()) {
                val daysAgo = ChronoUnit.DAYS.between(date, today).toInt()
                val recentlyActive = daysAgo <= 7
                val isMissed = !recentlyActive && daysAgo % 9 == 0

                if (!isMissed) {
                    daySchedules.forEach { schedule ->
                        val seed = abs((date.toEpochDay() * 37 + index * 17).toInt())
                        val baseDuration = when (schedule.id) {
                            "1" -> 62
                            "2" -> 67
                            "3" -> 58
                            else -> 60
                        }
                        val baseVolume = when (schedule.id) {
                            "1" -> 5_400
                            "2" -> 6_300
                            "3" -> 7_100
                            else -> 5_800
                        }
                        result += CompletedWorkout(
                            id = "dummy-$date-${schedule.id}",
                            date = date,
                            scheduleId = schedule.id,
                            name = schedule.name,
                            durationMinutes = (baseDuration + seed % 13 - 6).coerceAtLeast(30),
                            volumeKg = (baseVolume + seed % 1_400 - 700).coerceAtLeast(1_500),
                            pointsEarned = 10,
                        )
                        index++
                    }
                }
            }
            date = date.plusDays(1)
        }

        return result.sortedBy { it.date }
    }

    private fun buildPointEntries(
        workouts: List<CompletedWorkout>,
        scheduledDays: Set<DayOfWeek>,
        today: LocalDate,
    ): List<PointEntry> {
        val entries = workouts.mapTo(mutableListOf()) {
            PointEntry(
                date = it.date,
                reason = PointReason.WORKOUT_ON_SCHEDULE,
                points = it.pointsEarned,
            )
        }

        val completed = workouts.mapTo(mutableSetOf()) { it.date }
        if (completed.isNotEmpty()) {
            var cursor = completed.minOrNull() ?: today
            var streak = 0
            while (!cursor.isAfter(today)) {
                if (cursor.dayOfWeek in scheduledDays) {
                    if (cursor in completed) {
                        streak++
                        if (streak % 7 == 0) {
                            entries += PointEntry(
                                date = cursor,
                                reason = PointReason.STREAK_BONUS_7,
                                points = 50,
                            )
                        }
                    } else {
                        streak = 0
                    }
                }
                cursor = cursor.plusDays(1)
            }
        }

        return entries.sortedWith(
            compareBy<PointEntry> { it.date }.thenBy { it.reason.ordinal },
        )
    }
}
