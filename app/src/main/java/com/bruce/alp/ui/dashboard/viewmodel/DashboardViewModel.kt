package com.bruce.alp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.data.model.PointEntry
import com.bruce.alp.data.model.UserProfile
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.DummyProgressRepository
import com.bruce.alp.data.repository.DummyUserRepository
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.domain.StreakCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class DashboardUiState(
    val username: String = "",
    val totalSessions: Int = 0,
    val currentStreak: Int = 0,
    val totalPoints: Int = 0,
    val monthlySessions: Int = 0,
)

class DashboardViewModel : ViewModel() {

    private val today = LocalDate.now()

    val uiState: StateFlow<DashboardUiState> = combine(
        DummyUserRepository.currentUser,
        DummyProgressRepository.completedWorkouts,
        DummyProgressRepository.pointEntries,
        ScheduleRepository.schedules,
    ) { user, workouts, points, schedules ->
        buildState(user, workouts, points, schedules)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(
            user = DummyUserRepository.currentUser.value,
            workouts = DummyProgressRepository.completedWorkouts.value,
            points = DummyProgressRepository.pointEntries.value,
            schedules = ScheduleRepository.schedules.value,
        ),
    )

    private fun buildState(
        user: UserProfile,
        workouts: List<CompletedWorkout>,
        points: List<PointEntry>,
        schedules: List<WorkoutSchedule>,
    ): DashboardUiState {
        val scheduledDays = schedules
            .filter { it.isActive }
            .flatMapTo(mutableSetOf()) { it.days }
        val currentMonth = YearMonth.from(today)

        return DashboardUiState(
            username = user.username,
            totalSessions = workouts.size,
            currentStreak = StreakCalculator.currentStreak(
                completedDates = StreakCalculator.completedDates(workouts),
                scheduledDays = scheduledDays,
                today = today,
            ),
            totalPoints = points.sumOf { it.points },
            monthlySessions = workouts.count { YearMonth.from(it.date) == currentMonth },
        )
    }
}
