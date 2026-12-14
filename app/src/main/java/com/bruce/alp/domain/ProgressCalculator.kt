package com.bruce.alp.domain

import com.bruce.alp.data.model.CompletedWorkout
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class WeeklyProgress(
    val weekStart: LocalDate,
    val sessions: Int,
    val volumeKg: Int,
)

data class ProgressSummary(
    val totalSessions: Int,
    val totalMinutes: Int,
    val totalVolumeKg: Int,
    val averageSessionsPerWeek: Float,
)

/** Agregasi mingguan murni untuk grafik Progres. */
object ProgressCalculator {

    fun weeklyProgress(
        workouts: List<CompletedWorkout>,
        weeks: Int,
        today: LocalDate,
    ): List<WeeklyProgress> {
        if (weeks <= 0) return emptyList()

        val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return (weeks - 1 downTo 0).map { offset ->
            val start = currentWeekStart.minusWeeks(offset.toLong())
            val end = start.plusDays(6)
            val inWeek = workouts.filter { !it.date.isBefore(start) && !it.date.isAfter(end) }
            WeeklyProgress(
                weekStart = start,
                sessions = inWeek.size,
                volumeKg = inWeek.sumOf { it.volumeKg },
            )
        }
    }

    fun summary(workouts: List<CompletedWorkout>, weeksSpan: Int = 12): ProgressSummary {
        val span = weeksSpan.coerceAtLeast(1)
        return ProgressSummary(
            totalSessions = workouts.size,
            totalMinutes = workouts.sumOf { it.durationMinutes },
            totalVolumeKg = workouts.sumOf { it.volumeKg },
            averageSessionsPerWeek = workouts.size.toFloat() / span,
        )
    }
}
