package com.onemorerep.features.workouts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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

@Composable
fun WorkoutListRoute(
    onWorkoutClick: (Long) -> Unit,
    viewModel: WorkoutListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WorkoutListScreen(
        uiState = uiState,
        onWorkoutClick = onWorkoutClick,
        onStartWorkout = { viewModel.startWorkout(onStarted = onWorkoutClick) },
    )
}

@Composable
fun WorkoutListScreen(
    uiState: WorkoutListUiState,
    onWorkoutClick: (Long) -> Unit,
    onStartWorkout: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Workouts")
        Button(
            onClick = onStartWorkout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(if (uiState.hasActiveWorkout) "Continue workout" else "Start workout")
        }
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            uiState.workouts.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No workouts yet.", style = MaterialTheme.typography.bodyLarge)
            }
            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(uiState.workouts, key = { it.id }) { workout ->
                    WorkoutRow(workout = workout, onClick = { onWorkoutClick(workout.id) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun WorkoutRow(workout: WorkoutEntity, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "open workout", onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(formatDateTime(workout.startedAt), style = MaterialTheme.typography.titleMedium)
        if (workout.finishedAt == null) {
            Text("In progress", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        } else {
            Text(
                text = "Finished · ${formatDuration(workout.startedAt, workout.finishedAt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WorkoutListPreview() {
    OneMoreRepTheme {
        Surface {
            WorkoutListScreen(
                uiState = WorkoutListUiState(
                    workouts = listOf(
                        WorkoutEntity(id = 2, startedAt = 1_765_560_600_000),
                        WorkoutEntity(id = 1, startedAt = 1_765_400_000_000, finishedAt = 1_765_403_300_000),
                    ),
                    isLoading = false,
                ),
                onWorkoutClick = {},
                onStartWorkout = {},
            )
        }
    }
}
