package com.bruce.alp.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.DummyProgressRepository
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.domain.DayStatus
import com.bruce.alp.domain.StreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

data class CalendarDay(
    val date: LocalDate,
    val status: DayStatus,
    val isToday: Boolean,
)

data class CalendarSession(
    val scheduleId: String,
    val name: String,
    val time: LocalTime,
    val durationMinutes: Int?,
    val status: DayStatus,
)

data class CalendarUiState(
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = null,
    val days: List<CalendarDay> = emptyList(),
    val sessions: List<CalendarSession> = emptyList(),
    val completedSessions: Int = 0,
    val missedSessions: Int = 0,
    val compliance: Float = 0f,
)

class CalendarViewModel : ViewModel() {

    private val today = LocalDate.now()
    private val displayedMonth = MutableStateFlow(YearMonth.from(today))
    private val selectedDate = MutableStateFlow<LocalDate?>(null)

    private val schedules = ScheduleRepository.schedules
    private val workouts = DummyProgressRepository.completedWorkouts

    val uiState: StateFlow<CalendarUiState> = combine(
        schedules,
        workouts,
        displayedMonth,
        selectedDate,
    ) { scheduleList, workoutList, month, selected ->
        buildState(scheduleList, workoutList, month, selected)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(
            scheduleList = schedules.value,
            workouts = workouts.value,
            month = YearMonth.from(today),
            selected = null,
        ),
    )

    fun onPreviousMonth() {
        displayedMonth.value = displayedMonth.value.minusMonths(1)
        selectedDate.value = null
    }

    fun onNextMonth() {
        displayedMonth.value = displayedMonth.value.plusMonths(1)
        selectedDate.value = null
    }

    fun onDateSelected(date: LocalDate) {
        selectedDate.value = date
    }

    fun onDismissDetail() {
        selectedDate.value = null
    }

    private fun buildState(
        scheduleList: List<WorkoutSchedule>,
        workouts: List<CompletedWorkout>,
        month: YearMonth,
        selected: LocalDate?,
    ): CalendarUiState {
        val activeSchedules = scheduleList.filter { it.isActive }
        val scheduledDays = activeSchedules.flatMapTo(mutableSetOf()) { it.days }
        val completedDates = StreakCalculator.completedDates(workouts)

        val days = (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            CalendarDay(
                date = date,
                status = StreakCalculator.statusFor(date, completedDates, scheduledDays, today),
                isToday = date == today,
            )
        }

        val sessions = selected?.let { date ->
            activeSchedules
                .filter { date.dayOfWeek in it.days }
                .map { schedule ->
                    val workout = workouts.firstOrNull {
                        it.date == date && it.scheduleId == schedule.id
                    }
                    CalendarSession(
                        scheduleId = schedule.id,
                        name = schedule.name,
                        time = schedule.time,
                        durationMinutes = workout?.durationMinutes,
                        status = when {
                            workout != null -> DayStatus.COMPLETED
                            date.isBefore(today) -> DayStatus.MISSED
                            else -> DayStatus.SCHEDULED
                        },
                    )
                }
                .sortedBy { it.time }
        }.orEmpty()

        val compliance = StreakCalculator.monthCompliance(
            workouts = workouts,
            scheduledDays = scheduledDays,
            month = month,
            today = today,
        )

        return CalendarUiState(
            displayedMonth = month,
            selectedDate = selected,
            days = days,
            sessions = sessions,
            completedSessions = compliance.completedSessions,
            missedSessions = compliance.missedSessions,
            compliance = compliance.compliance,
        )
    }
}
