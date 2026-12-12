package com.onemorerep.features.workouts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemorerep.data.local.WorkoutEntity
import com.onemorerep.data.local.WorkoutSetEntity
import com.onemorerep.data.repository.ExerciseRepository
import com.onemorerep.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// The sets of one exercise inside a workout, e.g. "Bench Press: 3 sets".
data class ExerciseSets(
    val exerciseId: Long,
    val exerciseName: String,
    val sets: List<WorkoutSetEntity>,
)

data class WorkoutDetailUiState(
    val workout: WorkoutEntity? = null,
    val exerciseGroups: List<ExerciseSets> = emptyList(),
    val isLoading: Boolean = true,
)

// Groups sets by exercise, keeping the order in which exercises were first done.
fun groupSetsByExercise(
    sets: List<WorkoutSetEntity>,
    exerciseNames: Map<Long, String>,
): List<ExerciseSets> =
    sets.groupBy { it.exerciseId }.map { (exerciseId, setsOfExercise) ->
        ExerciseSets(
            exerciseId = exerciseId,
            exerciseName = exerciseNames[exerciseId] ?: "Unknown exercise",
            sets = setsOfExercise,
        )
    }

@HiltViewModel
class WorkoutDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository,
    exerciseRepository: ExerciseRepository,
) : ViewModel() {

    // The "id" from the route "workouts/{id}".
    private val workoutId: Long = checkNotNull(savedStateHandle["id"])

    // Rebuilt every time the workout, its sets or the exercise catalog change in Room.
    val uiState: StateFlow<WorkoutDetailUiState> = combine(
        workoutRepository.observeWorkout(workoutId),
        workoutRepository.observeSets(workoutId),
        exerciseRepository.observeExercises(),
    ) { workout, sets, exercises ->
        val exerciseNames = exercises.associate { it.id to it.name }
        WorkoutDetailUiState(
            workout = workout,
            exerciseGroups = groupSetsByExercise(sets, exerciseNames),
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutDetailUiState())

    fun deleteSet(set: WorkoutSetEntity) {
        viewModelScope.launch { workoutRepository.deleteSet(set) }
    }

    // Sets finishedAt. The screen then hides "Add exercise", "Add set" and "Finish workout".
    fun finishWorkout() {
        viewModelScope.launch { workoutRepository.finishWorkout(workoutId) }
    }
}
