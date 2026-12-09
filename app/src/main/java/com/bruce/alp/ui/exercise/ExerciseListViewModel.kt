package com.bruce.alp.ui.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.EquipmentFilter
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup
import com.bruce.alp.data.repository.ExerciseLoadState
import com.bruce.alp.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExerciseListUiState(
    val query: String = "",
    val selectedMuscle: MuscleGroup? = null,
    val selectedEquipment: EquipmentFilter? = null,
    val exercises: List<Exercise> = emptyList(),
    val loadState: ExerciseLoadState = ExerciseLoadState.IDLE,
    val downloaded: Int = 0,
    val total: Int = 0,
)

class ExerciseListViewModel : ViewModel() {

    private var allExercises: List<Exercise> = ExerciseRepository.getAll()

    private val _uiState = MutableStateFlow(
        ExerciseListUiState(
            exercises = allExercises,
            loadState = ExerciseRepository.loadState.value,
        ),
    )
    val uiState: StateFlow<ExerciseListUiState> = _uiState.asStateFlow()

    init {
        // Daftar gerakan bisa berubah setelah unduhan selesai, jadi dipantau terus.
        viewModelScope.launch {
            ExerciseRepository.exercises.collect { list ->
                allExercises = list
                _uiState.update { current ->
                    current.copy(exercises = filter(current.query, current.selectedMuscle, current.selectedEquipment))
                }
            }
        }
        viewModelScope.launch {
            ExerciseRepository.loadState.collect { state ->
                _uiState.update { it.copy(loadState = state) }
            }
        }
        viewModelScope.launch {
            ExerciseRepository.progress.collect { progress ->
                _uiState.update { it.copy(downloaded = progress.loaded, total = progress.total) }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { current ->
            current.copy(
                query = query,
                exercises = filter(query, current.selectedMuscle, current.selectedEquipment),
            )
        }
    }

    fun onMuscleSelected(muscle: MuscleGroup?) {
        _uiState.update { current ->
            current.copy(
                selectedMuscle = muscle,
                exercises = filter(current.query, muscle, current.selectedEquipment),
            )
        }
    }

    fun onEquipmentSelected(equipment: EquipmentFilter?) {
        _uiState.update { current ->
            current.copy(
                selectedEquipment = equipment,
                exercises = filter(current.query, current.selectedMuscle, equipment),
            )
        }
    }

    fun onRetry() {
        ExerciseRepository.retry()
    }

    private fun filter(
        query: String,
        muscle: MuscleGroup?,
        equipment: EquipmentFilter?,
    ): List<Exercise> {
        val keyword = query.trim()
        return allExercises.filter { exercise ->
            val matchesMuscle = muscle == null || exercise.muscle == muscle
            val matchesQuery = keyword.isEmpty() ||
                exercise.name.contains(keyword, ignoreCase = true) ||
                exercise.equipment.contains(keyword, ignoreCase = true) ||
                exercise.targetMuscles.any { it.contains(keyword, ignoreCase = true) }
            val matchesEquipment = equipment == null || equipment.matches(exercise.equipment)
            matchesMuscle && matchesQuery && matchesEquipment
        }
    }
}
