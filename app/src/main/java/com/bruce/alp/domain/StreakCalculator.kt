package com.bruce.alp.domain

import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.data.model.StreakInfo
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** Status visual satu tanggal di kalender / strip streak. */
enum class DayStatus {
    COMPLETED,
    MISSED,
    SCHEDULED,
    REST,
}

data class MonthCompliance(
    val completedSessions: Int,
    val missedSessions: Int,
    val compliance: Float,
)

/**
 * Semua logika streak & kepatuhan jadwal di sini murni Kotlin (tanpa
 * Android/Compose) supaya mudah dites dan nanti bisa dipakai ulang oleh
 * backend/domain layer.
 */
object StreakCalculator {

    // Batas aman agar perhitungan tidak berputar tanpa henti bila data kosong.
    private const val MAX_LOOKBACK_DAYS = 3650L

    fun completedDates(workouts: List<CompletedWorkout>): Set<LocalDate> =
        workouts.mapTo(mutableSetOf()) { it.date }

    fun isScheduled(date: LocalDate, scheduledDays: Set<DayOfWeek>): Boolean =
        date.dayOfWeek in scheduledDays

    fun statusFor(
        date: LocalDate,
        completedDates: Set<LocalDate>,
        scheduledDays: Set<DayOfWeek>,
        today: LocalDate,
    ): DayStatus {
        if (date in completedDates) return DayStatus.COMPLETED
        if (!isScheduled(date, scheduledDays)) return DayStatus.REST
        return if (date.isBefore(today)) DayStatus.MISSED else DayStatus.SCHEDULED
    }

    /**
     * Hari istirahat dilewati tanpa memutus streak. Satu hari terjadwal yang
     * terlewat (sebelum hari ini) mereset streak ke 0. Sesi hari ini yang belum
     * dikerjakan dianggap pending dan tidak langsung memutus streak.
     */
    fun currentStreak(
        completedDates: Set<LocalDate>,
        scheduledDays: Set<DayOfWeek>,
        today: LocalDate,
    ): Int {
        if (scheduledDays.isEmpty()) return 0

        var cursor = today
        var streak = 0
        var checked = 0L
        while (checked < MAX_LOOKBACK_DAYS) {
            if (isScheduled(cursor, scheduledDays)) {
                when {
                    cursor in completedDates -> streak++
                    cursor.isBefore(today) -> return streak
                }
            }
            cursor = cursor.minusDays(1)
            checked++
        }
        return streak
    }

    fun longestStreak(
        completedDates: Set<LocalDate>,
        scheduledDays: Set<DayOfWeek>,
        today: LocalDate,
    ): Int {
        if (completedDates.isEmpty() || scheduledDays.isEmpty()) return 0

        var cursor = completedDates.minOrNull() ?: return 0
        var streak = 0
        var longest = 0
        while (!cursor.isAfter(today)) {
            if (isScheduled(cursor, scheduledDays)) {
                if (cursor in completedDates) {
                    streak++
                    if (streak > longest) longest = streak
                } else {
                    streak = 0
                }
            }
            cursor = cursor.plusDays(1)
        }
        return longest
    }

    fun streakInfo(
        workouts: List<CompletedWorkout>,
        scheduledDays: Set<DayOfWeek>,
        today: LocalDate,
    ): StreakInfo {
        val completed = completedDates(workouts)
        return StreakInfo(
            current = currentStreak(completed, scheduledDays, today),
            longest = longestStreak(completed, scheduledDays, today),
        )
    }

    fun monthCompliance(
        workouts: List<CompletedWorkout>,
        scheduledDays: Set<DayOfWeek>,
        month: YearMonth,
        today: LocalDate,
    ): MonthCompliance {
        val completed = completedDates(workouts)
        val completedSessions = workouts.count { YearMonth.from(it.date) == month }

        // Tanggal terjadwal yang sudah lewat, plus hari ini bila sudah selesai.
        // Hari ini yang belum dikerjakan tidak dihitung sebagai bolos.
        val scheduledDates = (1..month.lengthOfMonth())
            .map { month.atDay(it) }
            .filter { isScheduled(it, scheduledDays) }
            .filter { it.isBefore(today) || it in completed }

        val missed = scheduledDates.count { it !in completed }
        val completedScheduled = scheduledDates.count { it in completed }
        val compliance = if (scheduledDates.isEmpty()) {
            0f
        } else {
            completedScheduled.toFloat() / scheduledDates.size
        }

        return MonthCompliance(
            completedSessions = completedSessions,
            missedSessions = missed,
            compliance = compliance,
        )
    }

    /**
     * Status Senin sampai Minggu pada minggu berjalan. Dipakai strip streak
     * di layar Poin & Streak supaya urutan harinya selalu tetap.
     */
    fun statusesForWeek(
        completedDates: Set<LocalDate>,
        scheduledDays: Set<DayOfWeek>,
        today: LocalDate,
    ): List<Pair<LocalDate, DayStatus>> {
        val monday = today.with(DayOfWeek.MONDAY)
        return (0L..6L).map { offset ->
            val date = monday.plusDays(offset)
            date to statusFor(date, completedDates, scheduledDays, today)
        }
    }
}
