package com.onemorerep.features.exercises

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.data.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ExerciseDetailUiState(
    val exercise: ExerciseEntity? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: ExerciseRepository,
) : ViewModel() {

    // The "id" from the route "exercises/{id}".
    private val exerciseId: Long = checkNotNull(savedStateHandle["id"])

    val uiState: StateFlow<ExerciseDetailUiState> = repository.observeExercise(exerciseId)
        .map { ExerciseDetailUiState(exercise = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseDetailUiState())
}
