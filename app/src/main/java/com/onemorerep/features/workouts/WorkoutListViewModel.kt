package com.onemorerep.features.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemorerep.data.local.WorkoutEntity
import com.onemorerep.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WorkoutListUiState(
    val workouts: List<WorkoutEntity> = emptyList(), // newest first
    val isLoading: Boolean = true,
) {
    val hasActiveWorkout: Boolean get() = workouts.any { it.finishedAt == null }
}

@HiltViewModel
class WorkoutListViewModel @Inject constructor(
    private val repository: WorkoutRepository,
) : ViewModel() {

    val uiState: StateFlow<WorkoutListUiState> = repository.observeWorkouts()
        .map { WorkoutListUiState(workouts = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutListUiState())

    // Creates a workout (or finds the one in progress) and tells the screen which one to open.
    fun startWorkout(onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val workoutId = repository.startWorkout()
            onStarted(workoutId)
        }
    }
}
