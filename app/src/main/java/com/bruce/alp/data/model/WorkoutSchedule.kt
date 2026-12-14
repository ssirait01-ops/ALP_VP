package com.bruce.alp.data.model

import java.time.DayOfWeek
import java.time.LocalTime

data class ScheduleExercise(
    val name: String,
    val sets: Int,
    val reps: Int,
    /** ID gerakan di panduan (ExerciseRepository). Kosong = dicocokkan lewat nama. */
    val exerciseId: String? = null,
)

data class WorkoutSchedule(
    val id: String,
    val name: String,
    val days: Set<DayOfWeek>,
    val time: LocalTime,
    val exercises: List<ScheduleExercise> = emptyList(),
    val isActive: Boolean = true,
    val reminderEnabled: Boolean = true,
    /** Sesi yang mulai sebelum waktu ini tidak dihitung bolos. */
    val updatedAtMillis: Long = 0L,
)

enum class MessageStyle {
    SANTAI,
    TEGAS,
    LUCU,
}

data class ReminderSettings(
    val beforeWorkoutEnabled: Boolean = true,
    val startWorkoutEnabled: Boolean = true,
    val missedWorkoutEnabled: Boolean = true,
    val messageStyle: MessageStyle = MessageStyle.SANTAI,
)
