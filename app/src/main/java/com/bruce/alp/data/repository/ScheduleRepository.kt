package com.bruce.alp.data.repository

import android.content.Context
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.model.ReminderSettings
import com.bruce.alp.data.model.ScheduleExercise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.DayOfWeek
import java.time.LocalTime

object ScheduleRepository {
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

    private val _schedules = MutableStateFlow(defaultSchedules)
    val schedules: StateFlow<List<WorkoutSchedule>> = _schedules.asStateFlow()

    private val _settings = MutableStateFlow(ReminderSettings())
    val settings: StateFlow<ReminderSettings> = _settings.asStateFlow()

    fun init(context: Context) {
        // Initialization if needed
    }

    fun findSchedule(id: String): WorkoutSchedule? =
        _schedules.value.find { it.id == id }

    fun hasCompletionBetween(startMillis: Long, endMillis: Long): Boolean = false

    fun setActive(id: String, active: Boolean) {
        _schedules.update { list ->
            list.map { if (it.id == id) it.copy(isActive = active, updatedAtMillis = System.currentTimeMillis()) else it }
        }
    }

    fun save(schedule: WorkoutSchedule) {
        _schedules.update { list ->
            val existing = list.find { it.id == schedule.id }
            if (existing != null) {
                list.map { if (it.id == schedule.id) schedule.copy(updatedAtMillis = System.currentTimeMillis()) else it }
            } else {
                list + schedule.copy(updatedAtMillis = System.currentTimeMillis())
            }
        }
    }

    fun delete(id: String) {
        _schedules.update { list -> list.filter { id != it.id } }
    }

    fun updateSettings(newSettings: ReminderSettings) {
        _settings.value = newSettings
    }
}
