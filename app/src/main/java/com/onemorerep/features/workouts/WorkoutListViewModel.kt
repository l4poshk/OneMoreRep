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
import javax.inject.Inject

data class WorkoutListUiState(
    val workouts: List<WorkoutEntity> = emptyList(), // newest first
    val isLoading: Boolean = true,
)

@HiltViewModel
class WorkoutListViewModel @Inject constructor(
    repository: WorkoutRepository,
) : ViewModel() {

    val uiState: StateFlow<WorkoutListUiState> = repository.observeWorkouts()
        .map { WorkoutListUiState(workouts = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutListUiState())
}
