package com.onemorerep.features.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.data.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExerciseListUiState(
    val exercises: List<ExerciseEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

@HiltViewModel
class ExerciseListViewModel @Inject constructor(
    private val repository: ExerciseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseListUiState())
    val uiState: StateFlow<ExerciseListUiState> = _uiState.asStateFlow()

    init {
        // Room is the source of truth: every change in the table updates the list.
        viewModelScope.launch {
            repository.observeExercises().collect { exercises ->
                _uiState.update { it.copy(exercises = exercises) }
            }
        }
        // Download the catalog automatically only the first time (empty cache).
        viewModelScope.launch {
            if (repository.observeExercises().first().isEmpty()) {
                refresh()
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                repository.refreshExercises()
            } catch (e: CancellationException) {
                throw e // the screen was closed; don't treat it as a network error
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Couldn't load exercises. Check your connection.") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
