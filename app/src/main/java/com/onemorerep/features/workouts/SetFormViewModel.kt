package com.onemorerep.features.workouts

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemorerep.data.local.WorkoutSetEntity
import com.onemorerep.data.repository.ExerciseRepository
import com.onemorerep.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SetFormUiState(
    val exerciseName: String = "",
    val weightText: String = "",
    val repsText: String = "",
    val errorMessage: String? = null,
    val savedMessage: String? = null, // shown after a new set is saved
    val isEditing: Boolean = false, // true when an existing set is opened
    val isDone: Boolean = false, // true after an edited set is saved: the screen closes
    val restSecondsLeft: Int = 0, // 0 = the rest timer is not running
    val restFinished: Boolean = false, // the last rest ran down to zero
)

// The form text and the rest timer live in the ViewModel, so they survive screen rotation.
@HiltViewModel
class SetFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
) : ViewModel() {

    // Arguments of the route "workouts/{id}/set?exerciseId={exerciseId}&setId={setId}".
    private val workoutId: Long = checkNotNull(savedStateHandle["id"])
    private var exerciseId: Long = savedStateHandle["exerciseId"] ?: 0L
    private val setId: Long = savedStateHandle["setId"] ?: 0L

    private var editingSet: WorkoutSetEntity? = null
    private var savedSetsCount = 0
    private var restTimerJob: Job? = null

    private val _uiState = MutableStateFlow(SetFormUiState(isEditing = setId != 0L))
    val uiState: StateFlow<SetFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Editing: start from the saved set. Adding: prefill with the last set of this exercise.
            val startSet = if (setId != 0L) {
                workoutRepository.getSet(setId)?.also { set ->
                    editingSet = set
                    exerciseId = set.exerciseId
                }
            } else {
                workoutRepository.getLastSet(exerciseId)
            }
            val exercise = exerciseRepository.observeExercise(exerciseId).first()
            _uiState.update {
                it.copy(
                    exerciseName = exercise?.name ?: "Unknown exercise",
                    weightText = startSet?.let { set -> formatWeight(set.weightKg) } ?: "",
                    repsText = startSet?.reps?.toString() ?: "",
                )
            }
        }
    }

    fun onWeightChange(text: String) {
        _uiState.update { it.copy(weightText = text, errorMessage = null, savedMessage = null) }
    }

    fun onRepsChange(text: String) {
        _uiState.update { it.copy(repsText = text, errorMessage = null, savedMessage = null) }
    }

    fun save() {
        val state = _uiState.value
        when (val input = validateSetInput(state.weightText, state.repsText)) {
            is SetInput.Invalid -> _uiState.update { it.copy(errorMessage = input.message) }
            is SetInput.Valid -> viewModelScope.launch { saveValidSet(input) }
        }
    }

    private suspend fun saveValidSet(input: SetInput.Valid) {
        val existing = editingSet
        if (existing != null) {
            workoutRepository.saveSet(existing.copy(weightKg = input.weightKg, reps = input.reps))
            _uiState.update { it.copy(isDone = true) }
        } else {
            workoutRepository.saveSet(
                WorkoutSetEntity(
                    workoutId = workoutId,
                    exerciseId = exerciseId,
                    weightKg = input.weightKg,
                    reps = input.reps,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            // The values stay in the form, so the next set is prefilled with the previous one.
            savedSetsCount++
            _uiState.update { it.copy(savedMessage = "Saved $savedSetsCount set(s). Log the next one or go back.") }
            startRest(DEFAULT_REST_SECONDS)
        }
    }

    fun startRest(seconds: Int) {
        val endTime = SystemClock.elapsedRealtime() + seconds * 1000L
        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            while (true) {
                val secondsLeft = remainingRestSeconds(endTime, SystemClock.elapsedRealtime())
                _uiState.update { it.copy(restSecondsLeft = secondsLeft, restFinished = secondsLeft == 0) }
                if (secondsLeft == 0) break
                delay(250) // check 4 times a second so the display never skips a second
            }
        }
    }

    fun stopRest() {
        restTimerJob?.cancel()
        _uiState.update { it.copy(restSecondsLeft = 0, restFinished = false) }
    }
}
