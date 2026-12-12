package com.onemorerep.features.workouts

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    viewModel: WorkoutDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WorkoutDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onDeleteSet = viewModel::deleteSet,
    )
}

@Composable
fun WorkoutDetailScreen(
    uiState: WorkoutDetailUiState,
    onBack: () -> Unit,
    onDeleteSet: (WorkoutSetEntity) -> Unit,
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
            else -> WorkoutDetailContent(workout, uiState.exerciseGroups, onDeleteSet)
        }
    }
}

@Composable
private fun WorkoutDetailContent(
    workout: WorkoutEntity,
    exerciseGroups: List<ExerciseSets>,
    onDeleteSet: (WorkoutSetEntity) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            WorkoutSummary(workout)
            HorizontalDivider()
        }
        if (exerciseGroups.isEmpty()) {
            item {
                Text(
                    text = "No sets yet.",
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
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
                )
            }
            items(group.sets, key = { "set-${it.id}" }) { set ->
                val setNumber = group.sets.indexOf(set) + 1
                SetRow(
                    setNumber = setNumber,
                    set = set,
                    exerciseName = group.exerciseName,
                    onDelete = { onDeleteSet(set) },
                )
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
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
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
                onDeleteSet = {},
            )
        }
    }
}
