package com.bruce.alp.ui.exercise

import androidx.lifecycle.ViewModel
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup
import com.bruce.alp.data.repository.DummyExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ExerciseListUiState(
    val query: String = "",
    val selectedMuscle: MuscleGroup? = null,
    val exercises: List<Exercise> = emptyList(),
)

class ExerciseListViewModel : ViewModel() {

    private val allExercises = DummyExerciseRepository.getAll()

    private val _uiState = MutableStateFlow(ExerciseListUiState(exercises = allExercises))
    val uiState: StateFlow<ExerciseListUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.update { current ->
            current.copy(
                query = query,
                exercises = filter(query, current.selectedMuscle),
            )
        }
    }

    fun onMuscleSelected(muscle: MuscleGroup?) {
        _uiState.update { current ->
            current.copy(
                selectedMuscle = muscle,
                exercises = filter(current.query, muscle),
            )
        }
    }

    private fun filter(query: String, muscle: MuscleGroup?): List<Exercise> {
        val keyword = query.trim()
        return allExercises.filter { exercise ->
            val matchesMuscle = muscle == null || exercise.muscle == muscle
            val matchesQuery = keyword.isEmpty() ||
                exercise.name.contains(keyword, ignoreCase = true) ||
                exercise.equipment.contains(keyword, ignoreCase = true)
            matchesMuscle && matchesQuery
        }
    }
}
