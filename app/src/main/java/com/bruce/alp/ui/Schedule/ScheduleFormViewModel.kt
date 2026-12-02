package com.bruce.alp.ui.schedule

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.bruce.alp.R
import com.bruce.alp.data.model.ScheduleExercise
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.navigation.Routes
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

data class ScheduleFormUiState(
    val isEditing: Boolean = false,
    val name: String = "",
    val days: Set<DayOfWeek> = emptySet(),
    val time: LocalTime = LocalTime.of(18, 0),
    val exercises: List<ScheduleExercise> = emptyList(),
    val reminderEnabled: Boolean = true,
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val daysError: Int? = null,
)

class ScheduleFormViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val existing: WorkoutSchedule? =
        savedStateHandle.get<String>(Routes.ARG_SCHEDULE_ID)
            ?.let(ScheduleRepository::findSchedule)

    var uiState by mutableStateOf(
        existing?.let {
            ScheduleFormUiState(
                isEditing = true,
                name = it.name,
                days = it.days,
                time = it.time,
                exercises = it.exercises,
                reminderEnabled = it.reminderEnabled,
            )
        } ?: ScheduleFormUiState(),
    )
        private set

    fun onNameChange(value: String) {
        uiState = uiState.copy(name = value, nameError = null)
    }

    fun onDayToggle(day: DayOfWeek) {
        val days = if (day in uiState.days) uiState.days - day else uiState.days + day
        uiState = uiState.copy(days = days, daysError = null)
    }

    fun onTimeChange(time: LocalTime) {
        uiState = uiState.copy(time = time)
    }

    fun onReminderChange(enabled: Boolean) {
        uiState = uiState.copy(reminderEnabled = enabled)
    }

    fun onAddExercise(exercise: ScheduleExercise) {
        uiState = uiState.copy(exercises = uiState.exercises + exercise)
    }

    fun onRemoveExercise(index: Int) {
        uiState = uiState.copy(exercises = uiState.exercises.filterIndexed { i, _ -> i != index })
    }

    /** @return true jika tersimpan. */
    fun save(): Boolean {
        val nameError = if (uiState.name.isBlank()) R.string.error_schedule_name else null
        val daysError = if (uiState.days.isEmpty()) R.string.error_schedule_days else null
        if (nameError != null || daysError != null) {
            uiState = uiState.copy(nameError = nameError, daysError = daysError)
            return false
        }
        ScheduleRepository.save(
            WorkoutSchedule(
                id = existing?.id ?: UUID.randomUUID().toString(),
                name = uiState.name.trim(),
                days = uiState.days,
                time = uiState.time,
                exercises = uiState.exercises,
                isActive = existing?.isActive ?: true,
                reminderEnabled = uiState.reminderEnabled,
            ),
        )
        return true
    }

    fun delete() {
        existing?.let { ScheduleRepository.delete(it.id) }
    }
}
