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
    val timeText: String = "18:00",
    val time: LocalTime = LocalTime.of(18, 0),
    val exercises: List<ScheduleExercise> = emptyList(),
    val reminderEnabled: Boolean = true,
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val daysError: Int? = null,
    @param:StringRes val timeError: Int? = null,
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
                timeText = it.time.toTimeInput(),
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

    /**
     * Menerima ketikan bebas lalu merapikannya menjadi format jam.
     * Contoh: "1800" -> "18:00", "930" -> "9:30", "18" -> "18".
     */
    fun onTimeTextChange(value: String) {
        val digits = value.filter(Char::isDigit).take(4)
        uiState = uiState.copy(
            timeText = formatTimeDigits(digits),
            time = parseTimeDigits(digits) ?: uiState.time,
            timeError = null,
        )
    }

    /** Dipakai saat user memilih jam lewat dialog pemilih waktu. */
    fun onTimePicked(time: LocalTime) {
        uiState = uiState.copy(
            time = time,
            timeText = time.toTimeInput(),
            timeError = null,
        )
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
        val parsedTime = parseTimeDigits(uiState.timeText.filter(Char::isDigit))
        val timeError = if (parsedTime == null) R.string.error_schedule_time else null
        if (nameError != null || daysError != null || timeError != null) {
            uiState = uiState.copy(
                nameError = nameError,
                daysError = daysError,
                timeError = timeError,
            )
            return false
        }
        ScheduleRepository.save(
            WorkoutSchedule(
                id = existing?.id ?: UUID.randomUUID().toString(),
                name = uiState.name.trim(),
                days = uiState.days,
                time = parsedTime ?: uiState.time,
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

    private fun LocalTime.toTimeInput(): String = "%02d:%02d".format(hour, minute)

    private fun formatTimeDigits(digits: String): String = when {
        digits.length <= 2 -> digits
        digits.length == 3 && digits.take(2).toInt() > 23 -> "${digits[0]}:${digits.substring(1)}"
        else -> "${digits.take(2)}:${digits.drop(2)}"
    }

    private fun parseTimeDigits(digits: String): LocalTime? {
        if (digits.isEmpty() || digits.length > 4) return null
        val hour: Int
        val minute: Int
        when {
            digits.length <= 2 -> {
                hour = digits.toInt()
                minute = 0
            }
            digits.length == 3 && digits.take(2).toInt() > 23 -> {
                hour = digits[0].digitToInt()
                minute = digits.substring(1).toInt()
            }
            else -> {
                hour = digits.take(2).toInt()
                minute = digits.drop(2).toInt()
            }
        }
        return if (hour in 0..23 && minute in 0..59) LocalTime.of(hour, minute) else null
    }
}
