package com.onemorerep.features.workouts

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

data class ExercisePickerUiState(
    val exercises: List<ExerciseEntity> = emptyList(), // the whole cached catalog
    val isLoading: Boolean = true,
)

// Keeps the exercises whose name contains the search text (case doesn't matter).
fun filterExercises(exercises: List<ExerciseEntity>, query: String): List<ExerciseEntity> {
    val text = query.trim()
    return if (text.isEmpty()) exercises else exercises.filter { it.name.contains(text, ignoreCase = true) }
}

@HiltViewModel
class ExercisePickerViewModel @Inject constructor(
    repository: ExerciseRepository,
) : ViewModel() {

    // The picker only reads the catalog already saved in Room, so it works offline.
    val uiState: StateFlow<ExercisePickerUiState> = repository.observeExercises()
        .map { ExercisePickerUiState(exercises = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExercisePickerUiState())
}
