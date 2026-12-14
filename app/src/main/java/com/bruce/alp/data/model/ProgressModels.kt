package com.bruce.alp.data.model

import java.time.LocalDate

/** Satu sesi latihan yang sudah diselesaikan user. */
data class CompletedWorkout(
    val id: String,
    val date: LocalDate,
    val scheduleId: String,
    val name: String,
    val durationMinutes: Int,
    val volumeKg: Int,
    val pointsEarned: Int,
)

/** Alasan poin; label tampilan dipetakan ke strings.xml di layer UI. */
enum class PointReason {
    WORKOUT_ON_SCHEDULE,
    STREAK_BONUS_7,
    MILESTONE_30,
    EXTRA_WORKOUT,
}

data class PointEntry(
    val date: LocalDate,
    val reason: PointReason,
    val points: Int,
)

data class StreakInfo(
    val current: Int = 0,
    val longest: Int = 0,
)
