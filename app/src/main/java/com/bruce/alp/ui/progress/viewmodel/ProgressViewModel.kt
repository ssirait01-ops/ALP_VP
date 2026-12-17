package com.bruce.alp.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.data.repository.DummyProgressRepository
import com.bruce.alp.domain.ProgressCalculator
import com.bruce.alp.domain.ProgressSummary
import com.bruce.alp.domain.WeeklyProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

enum class ProgressRange(val weeks: Int) {
    FOUR_WEEKS(4),
    EIGHT_WEEKS(8),
    TWELVE_WEEKS(12),
}

data class ProgressUiState(
    val range: ProgressRange = ProgressRange.EIGHT_WEEKS,
    val summary: ProgressSummary = ProgressSummary(0, 0, 0, 0f),
    val weekly: List<WeeklyProgress> = emptyList(),
    val recentWorkouts: List<CompletedWorkout> = emptyList(),
) {
    val hasData: Boolean get() = recentWorkouts.isNotEmpty()
}

class ProgressViewModel : ViewModel() {

    private val selectedRange = MutableStateFlow(ProgressRange.EIGHT_WEEKS)

    val uiState: StateFlow<ProgressUiState> = combine(
        DummyProgressRepository.completedWorkouts,
        selectedRange,
    ) { workouts, range ->
        val today = LocalDate.now()
        ProgressUiState(
            range = range,
            summary = ProgressCalculator.summary(workouts),
            weekly = ProgressCalculator.weeklyProgress(workouts, range.weeks, today),
            recentWorkouts = workouts
                .sortedByDescending { it.date }
                .take(8),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgressUiState(
            range = selectedRange.value,
            summary = ProgressCalculator.summary(
                DummyProgressRepository.completedWorkouts.value,
            ),
            weekly = ProgressCalculator.weeklyProgress(
                DummyProgressRepository.completedWorkouts.value,
                selectedRange.value.weeks,
                LocalDate.now(),
            ),
            recentWorkouts = DummyProgressRepository.completedWorkouts.value
                .sortedByDescending { it.date }
                .take(8),
        ),
    )

    fun onRangeSelected(range: ProgressRange) {
        selectedRange.value = range
    }
}
