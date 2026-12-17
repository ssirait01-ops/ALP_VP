package com.bruce.alp.ui.points

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.data.model.PointEntry
import com.bruce.alp.data.model.StreakInfo
import com.bruce.alp.data.repository.DummyProgressRepository
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.domain.DayStatus
import com.bruce.alp.domain.PointsCalculator
import com.bruce.alp.domain.PointsLevelInfo
import com.bruce.alp.domain.StreakCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate

data class StreakDayUi(
    val date: LocalDate,
    val status: DayStatus,
)

data class StreakMilestone(
    val days: Int,
    val unlocked: Boolean,
)

data class PointsUiState(
    val streakInfo: StreakInfo = StreakInfo(),
    val weekDays: List<StreakDayUi> = emptyList(),
    val totalPoints: Int = 0,
    val levelInfo: PointsLevelInfo = PointsCalculator.levelInfo(0),
    val pointEntries: List<PointEntry> = emptyList(),
    val milestones: List<StreakMilestone> = emptyList(),
)

class PointsStreakViewModel : ViewModel() {

    private val today = LocalDate.now()
    private val milestones = listOf(3, 7, 14, 30)

    val uiState: StateFlow<PointsUiState> = combine(
        DummyProgressRepository.completedWorkouts,
        DummyProgressRepository.pointEntries,
        ScheduleRepository.schedules,
    ) { workouts, points, schedules ->
        buildState(
            workouts = workouts,
            points = points,
            scheduledDays = schedules
                .filter { it.isActive }
                .flatMapTo(mutableSetOf()) { it.days },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(
            workouts = DummyProgressRepository.completedWorkouts.value,
            points = DummyProgressRepository.pointEntries.value,
            scheduledDays = ScheduleRepository.schedules.value
                .filter { it.isActive }
                .flatMapTo(mutableSetOf()) { it.days },
        ),
    )

    private fun buildState(
        workouts: List<CompletedWorkout>,
        points: List<PointEntry>,
        scheduledDays: Set<DayOfWeek>,
    ): PointsUiState {
        val completedDates = StreakCalculator.completedDates(workouts)
        val streakInfo = StreakCalculator.streakInfo(workouts, scheduledDays, today)
        val totalPoints = points.sumOf { it.points }

        return PointsUiState(
            streakInfo = streakInfo,
            weekDays = StreakCalculator.statusesForWeek(
                completedDates = completedDates,
                scheduledDays = scheduledDays,
                today = today,
            ).map { (date, status) -> StreakDayUi(date, status) },
            totalPoints = totalPoints,
            levelInfo = PointsCalculator.levelInfo(totalPoints),
            pointEntries = points.sortedByDescending { it.date }.take(12),
            milestones = milestones.map { StreakMilestone(it, streakInfo.longest >= it) },
        )
    }
}
