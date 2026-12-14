package com.bruce.alp.domain

import com.bruce.alp.data.model.CompletedWorkout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class StreakCalculatorTest {

    // Senin, 7 Desember 2026.
    private val today = LocalDate.of(2026, 12, 7)
    private val scheduledDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)

    @Test
    fun restDaysDoNotBreakStreak() {
        val completed = setOf(
            LocalDate.of(2026, 12, 2), // Rabu
            LocalDate.of(2026, 12, 4), // Jumat
            today,                     // Senin
        )
        assertEquals(3, StreakCalculator.currentStreak(completed, scheduledDays, today))
    }

    @Test
    fun oneMissedScheduledDayResetsStreak() {
        val completed = setOf(
            LocalDate.of(2026, 12, 2), // Rabu, selesai
            today,                     // Senin, selesai (Jumat 4 Des bolos)
        )
        assertEquals(1, StreakCalculator.currentStreak(completed, scheduledDays, today))
    }

    @Test
    fun todayPendingDoesNotResetStreak() {
        val completed = setOf(
            LocalDate.of(2026, 12, 2),
            LocalDate.of(2026, 12, 4),
        )
        assertEquals(2, StreakCalculator.currentStreak(completed, scheduledDays, today))
    }

    @Test
    fun longestStreakKeepsBestRun() {
        val completed = setOf(
            LocalDate.of(2026, 12, 2),
            LocalDate.of(2026, 12, 4),
            today,
        )
        assertEquals(3, StreakCalculator.longestStreak(completed, scheduledDays, today))
    }

    @Test
    fun statusDistinguishesCompletedMissedScheduledAndRest() {
        val completed = setOf(today)
        assertEquals(
            DayStatus.COMPLETED,
            StreakCalculator.statusFor(today, completed, scheduledDays, today),
        )
        assertEquals(
            DayStatus.MISSED,
            StreakCalculator.statusFor(LocalDate.of(2026, 12, 4), completed, scheduledDays, today),
        )
        assertEquals(
            DayStatus.SCHEDULED,
            StreakCalculator.statusFor(LocalDate.of(2026, 12, 9), completed, scheduledDays, today),
        )
        assertEquals(
            DayStatus.REST,
            StreakCalculator.statusFor(LocalDate.of(2026, 12, 8), completed, scheduledDays, today),
        )
    }

    @Test
    fun weekStatusesRunMondayToSunday() {
        val wednesday = LocalDate.of(2026, 12, 9)
        val week = StreakCalculator.statusesForWeek(emptySet(), scheduledDays, wednesday)

        assertEquals(7, week.size)
        assertEquals(LocalDate.of(2026, 12, 7), week.first().first)
        assertEquals(DayOfWeek.MONDAY, week.first().first.dayOfWeek)
        assertEquals(LocalDate.of(2026, 12, 13), week.last().first)
        assertEquals(DayOfWeek.SUNDAY, week.last().first.dayOfWeek)

        assertEquals(DayStatus.MISSED, week.first().second)  // Senin sudah lewat
        assertEquals(DayStatus.REST, week[1].second)         // Selasa istirahat
        assertEquals(DayStatus.SCHEDULED, week[2].second)    // Rabu = hari ini
    }

    @Test
    fun complianceCountsOnlyPastScheduledDays() {
        val workouts = listOf(
            workout(LocalDate.of(2026, 12, 2)),
            workout(today),
        )
        val compliance = StreakCalculator.monthCompliance(
            workouts = workouts,
            scheduledDays = scheduledDays,
            month = YearMonth.of(2026, 12),
            today = today,
        )
        // Tanggal terjadwal <= hari ini: 2, 4, 7 Des -> 2 selesai, 1 terlewat.
        assertEquals(2, compliance.completedSessions)
        assertEquals(1, compliance.missedSessions)
        assertTrue(compliance.compliance in 0.66f..0.67f)
    }

    private fun workout(date: LocalDate) = CompletedWorkout(
        id = "test-$date",
        date = date,
        scheduleId = "1",
        name = "Test",
        durationMinutes = 60,
        volumeKg = 5_000,
        pointsEarned = 10,
    )
}
