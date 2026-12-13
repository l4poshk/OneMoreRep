package com.onemorerep.features.workouts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.core.ui.ScreenHeader
import com.onemorerep.data.local.ExerciseEntity

@Composable
fun ExercisePickerRoute(
    onBack: () -> Unit,
    onExercisePicked: (exerciseId: Long) -> Unit,
    viewModel: ExercisePickerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExercisePickerScreen(uiState = uiState, onBack = onBack, onExercisePicked = onExercisePicked)
}

@Composable
fun ExercisePickerScreen(
    uiState: ExercisePickerUiState,
    onBack: () -> Unit,
    onExercisePicked: (exerciseId: Long) -> Unit,
) {
    // The search text is simple UI state; rememberSaveable keeps it on rotation.
    var query by rememberSaveable { mutableStateOf("") }
    val shownExercises = filterExercises(uiState.exercises, query)

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Add exercise", onBack = onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            uiState.exercises.isEmpty() -> CenteredMessage(
                "No exercises saved yet. Open the Exercises tab and refresh the catalog first.",
            )
            shownExercises.isEmpty() -> CenteredMessage("No exercises match \"$query\".")
            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(shownExercises, key = { it.id }) { exercise ->
                    PickerRow(exercise = exercise, onClick = { onExercisePicked(exercise.id) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun PickerRow(exercise: ExerciseEntity, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "log a set", onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(exercise.name, style = MaterialTheme.typography.titleMedium)
        Text(
            exercise.category,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CenteredMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun ExercisePickerPreview() {
    OneMoreRepTheme {
        Surface {
            ExercisePickerScreen(
                uiState = ExercisePickerUiState(
                    exercises = listOf(
                        ExerciseEntity(1, "Bench Press", "", "Chest", "", null, null, 0),
                        ExerciseEntity(2, "Squat", "", "Legs", "", null, null, 0),
                    ),
                    isLoading = false,
                ),
                onBack = {},
                onExercisePicked = {},
            )
        }
    }
}
