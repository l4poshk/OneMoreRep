package com.onemorerep.features.workouts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.core.ui.ScreenHeader
import com.onemorerep.data.local.WorkoutEntity
import com.onemorerep.data.local.WorkoutSetEntity

@Composable
fun WorkoutDetailRoute(
    onBack: () -> Unit,
    onAddExercise: () -> Unit,
    onAddSet: (exerciseId: Long) -> Unit,
    onEditSet: (setId: Long) -> Unit,
    viewModel: WorkoutDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WorkoutDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onAddExercise = onAddExercise,
        onAddSet = onAddSet,
        onEditSet = onEditSet,
        onDeleteSet = viewModel::deleteSet,
        onFinishWorkout = viewModel::finishWorkout,
    )
}

@Composable
fun WorkoutDetailScreen(
    uiState: WorkoutDetailUiState,
    onBack: () -> Unit,
    onAddExercise: () -> Unit,
    onAddSet: (exerciseId: Long) -> Unit,
    onEditSet: (setId: Long) -> Unit,
    onDeleteSet: (WorkoutSetEntity) -> Unit,
    onFinishWorkout: () -> Unit,
) {
    val workout = uiState.workout
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Workout", onBack = onBack)
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            workout == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Workout not found.")
            }
            else -> {
                // One rule: no finishedAt means the workout is still in progress.
                val isActive = workout.finishedAt == null
                WorkoutDetailContent(
                    workout = workout,
                    exerciseGroups = uiState.exerciseGroups,
                    isActive = isActive,
                    onAddSet = onAddSet,
                    onEditSet = onEditSet,
                    onDeleteSet = onDeleteSet,
                    modifier = Modifier.weight(1f),
                )
                if (isActive) {
                    ActiveWorkoutButtons(onAddExercise = onAddExercise, onFinishWorkout = onFinishWorkout)
                }
            }
        }
    }
}

@Composable
private fun WorkoutDetailContent(
    workout: WorkoutEntity,
    exerciseGroups: List<ExerciseSets>,
    isActive: Boolean,
    onAddSet: (exerciseId: Long) -> Unit,
    onEditSet: (setId: Long) -> Unit,
    onDeleteSet: (WorkoutSetEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item {
            WorkoutSummary(workout)
            HorizontalDivider()
        }
        if (exerciseGroups.isEmpty()) {
            item {
                Text(
                    text = if (isActive) "No sets yet. Tap \"Add exercise\" to begin." else "No sets in this workout.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        exerciseGroups.forEach { group ->
            item(key = "exercise-${group.exerciseId}") {
                Text(
                    text = group.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
                        .semantics { heading() },
                )
            }
            items(group.sets, key = { "set-${it.id}" }) { set ->
                val setNumber = group.sets.indexOf(set) + 1
                SetRow(
                    setNumber = setNumber,
                    set = set,
                    exerciseName = group.exerciseName,
                    onClick = { onEditSet(set.id) },
                    onDelete = { onDeleteSet(set) },
                )
            }
            if (isActive) {
                item(key = "add-set-${group.exerciseId}") {
                    TextButton(
                        onClick = { onAddSet(group.exerciseId) },
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        Text("Add set")
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutSummary(workout: WorkoutEntity) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(formatDateTime(workout.startedAt), style = MaterialTheme.typography.titleMedium)
        if (workout.finishedAt == null) {
            Text("In progress", color = MaterialTheme.colorScheme.primary)
        } else {
            Text(
                text = "Finished · ${formatDuration(workout.startedAt, workout.finishedAt)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SetRow(
    setNumber: Int,
    set: WorkoutSetEntity,
    exerciseName: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    // Tapping a set opens it for editing; this also works in finished workouts.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "edit set", onClick = onClick)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Set $setNumber", modifier = Modifier.weight(1f))
        Text(
            text = "${formatWeight(set.weightKg)} kg × ${set.reps}",
            style = MaterialTheme.typography.bodyLarge,
        )
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete set $setNumber of $exerciseName")
        }
    }
}

// "Add exercise" and "Finish workout". Finishing asks for confirmation because it can't be undone.
@Composable
private fun ActiveWorkoutButtons(onAddExercise: () -> Unit, onFinishWorkout: () -> Unit) {
    var showFinishDialog by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(onClick = { showFinishDialog = true }, modifier = Modifier.weight(1f)) {
            Text("Finish workout")
        }
        Button(onClick = onAddExercise, modifier = Modifier.weight(1f)) {
            Text("Add exercise")
        }
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Finish workout?") },
            text = { Text("You won't be able to add new sets. Saved sets can still be edited.") },
            confirmButton = {
                TextButton(onClick = {
                    showFinishDialog = false
                    onFinishWorkout()
                }) { Text("Finish") }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WorkoutDetailPreview() {
    val sets = listOf(
        WorkoutSetEntity(id = 1, workoutId = 1, exerciseId = 7, weightKg = 60.0, reps = 8, createdAt = 0),
        WorkoutSetEntity(id = 2, workoutId = 1, exerciseId = 7, weightKg = 62.5, reps = 6, createdAt = 1),
    )
    OneMoreRepTheme {
        Surface {
            WorkoutDetailScreen(
                uiState = WorkoutDetailUiState(
                    workout = WorkoutEntity(id = 1, startedAt = 1_765_560_600_000),
                    exerciseGroups = listOf(ExerciseSets(7, "Bench Press", sets)),
                    isLoading = false,
                ),
                onBack = {},
                onAddExercise = {},
                onAddSet = {},
                onEditSet = {},
                onDeleteSet = {},
                onFinishWorkout = {},
            )
        }
    }
}
