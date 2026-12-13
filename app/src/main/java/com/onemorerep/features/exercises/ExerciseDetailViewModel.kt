package com.onemorerep.features.exercises

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.data.repository.ExerciseRepository
import com.onemorerep.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ExerciseDetailUiState(
    val exercise: ExerciseEntity? = null,
    val progress: List<ProgressPoint> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    exerciseRepository: ExerciseRepository,
    workoutRepository: WorkoutRepository,
) : ViewModel() {

    // The "id" from the route "exercises/{id}".
    private val exerciseId: Long = checkNotNull(savedStateHandle["id"])

    // The exercise and its sets both come from Room, so the chart updates after every saved set.
    val uiState: StateFlow<ExerciseDetailUiState> = combine(
        exerciseRepository.observeExercise(exerciseId),
        workoutRepository.observeSetsForExercise(exerciseId),
    ) { exercise, sets ->
        ExerciseDetailUiState(exercise = exercise, progress = maxWeightPerWorkout(sets), isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseDetailUiState())
}
