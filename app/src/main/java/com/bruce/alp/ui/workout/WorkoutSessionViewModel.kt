package com.bruce.alp.ui.workout

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.data.repository.ScheduleRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionExercise(
    val exercise: Exercise,
    val targetSets: Int,
    val completedSets: Int = 0,
)

data class WorkoutSessionUiState(
    val exercises: List<SessionExercise> = emptyList(),
    val elapsedSeconds: Long = 0L,
    val isFinished: Boolean = false,
) {
    val totalSets: Int get() = exercises.sumOf { it.targetSets }
    val completedSets: Int get() = exercises.sumOf { it.completedSets }
    val progress: Float
        get() = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets
}

class WorkoutSessionViewModel : ViewModel() {

    // Waktu mulai disimpan sekali; timer selalu dihitung dari selisih, bukan dari hitungan manual.
    private val startTime = SystemClock.elapsedRealtime()

    private val _uiState = MutableStateFlow(
        WorkoutSessionUiState(
            // Sementara (demo): satu gerakan dada, punggung, dan kaki, masing-masing 3 set.
            exercises = pickDemoExercises()
                .map { SessionExercise(exercise = it, targetSets = 3) },
        ),
    )
    val uiState: StateFlow<WorkoutSessionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                if (_uiState.value.isFinished) break
                _uiState.update { it.copy(elapsedSeconds = elapsedNow()) }
            }
        }
    }

    /** Tap set ke-[setNumber]: kalau sudah selesai, mundur satu langkah; kalau belum, selesaikan sampai set itu. */
    fun onSetClick(exerciseId: String, setNumber: Int) {
        if (_uiState.value.isFinished) return
        _uiState.update { current ->
            current.copy(
                exercises = current.exercises.map { item ->
                    if (item.exercise.id != exerciseId) {
                        item
                    } else {
                        val newCompleted = if (setNumber <= item.completedSets) setNumber - 1 else setNumber
                        item.copy(completedSets = newCompleted.coerceIn(0, item.targetSets))
                    }
                },
            )
        }
    }

    fun finishSession() {
        // Dicatat supaya pengingat "bolos" tidak berbunyi untuk latihan yang sudah dilakukan.
        if (!_uiState.value.isFinished) ScheduleRepository.markWorkoutCompleted()
        _uiState.update { it.copy(elapsedSeconds = elapsedNow(), isFinished = true) }
    }

    private fun elapsedNow(): Long = (SystemClock.elapsedRealtime() - startTime) / 1_000L

    private fun pickDemoExercises(): List<Exercise> {
        val all = ExerciseRepository.getAll()
        val picked = listOf(MuscleGroup.DADA, MuscleGroup.PUNGGUNG, MuscleGroup.KAKI)
            .mapNotNull { muscle -> all.firstOrNull { it.muscle == muscle } }
        return picked.ifEmpty { all.take(3) }
    }
}
