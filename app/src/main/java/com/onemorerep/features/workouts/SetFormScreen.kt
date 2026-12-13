package com.onemorerep.features.workouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.core.ui.ScreenHeader

@Composable
fun SetFormRoute(
    onBack: () -> Unit,
    viewModel: SetFormViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // After an edited set is saved, go back to the workout.
    LaunchedEffect(uiState.isDone) {
        if (uiState.isDone) onBack()
    }

    SetFormScreen(
        uiState = uiState,
        onBack = onBack,
        onWeightChange = viewModel::onWeightChange,
        onRepsChange = viewModel::onRepsChange,
        onSave = viewModel::save,
        onStartRest = viewModel::startRest,
        onStopRest = viewModel::stopRest,
    )
}

@Composable
fun SetFormScreen(
    uiState: SetFormUiState,
    onBack: () -> Unit,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onSave: () -> Unit,
    onStartRest: (seconds: Int) -> Unit,
    onStopRest: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = if (uiState.isEditing) "Edit set" else "Add set", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(uiState.exerciseName, style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = uiState.weightText,
                onValueChange = onWeightChange,
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = uiState.errorMessage != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = uiState.repsText,
                onValueChange = onRepsChange,
                label = { Text("Reps") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = uiState.errorMessage != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (uiState.errorMessage != null) {
                // liveRegion: TalkBack reads the error aloud as soon as it appears.
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Save set")
            }
            if (uiState.savedMessage != null) {
                Text(
                    text = uiState.savedMessage,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            // The rest timer is only needed while logging new sets.
            if (!uiState.isEditing) {
                RestTimerCard(
                    secondsLeft = uiState.restSecondsLeft,
                    finished = uiState.restFinished,
                    onStart = onStartRest,
                    onStop = onStopRest,
                )
            }
        }
    }
}

// Running: big countdown + Stop. Not running: buttons to start 1:00, 1:30 or 2:00.
@Composable
private fun RestTimerCard(
    secondsLeft: Int,
    finished: Boolean,
    onStart: (seconds: Int) -> Unit,
    onStop: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Rest timer", style = MaterialTheme.typography.titleMedium)
            if (secondsLeft > 0) {
                Text(
                    text = formatTimer(secondsLeft),
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.semantics { contentDescription = "$secondsLeft seconds of rest left" },
                )
                OutlinedButton(onClick = onStop) { Text("Stop") }
            } else {
                if (finished) {
                    Text(
                        text = "Rest is over. Time for the next set!",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    REST_PRESETS_SECONDS.forEach { seconds ->
                        OutlinedButton(
                            onClick = { onStart(seconds) },
                            // Without this TalkBack would read "1:30" as "one thirty".
                            modifier = Modifier.semantics { contentDescription = "Start $seconds seconds rest" },
                        ) {
                            Text(formatTimer(seconds))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SetFormPreview() {
    OneMoreRepTheme {
        Surface {
            SetFormScreen(
                uiState = SetFormUiState(
                    exerciseName = "Bench Press",
                    weightText = "60",
                    repsText = "8",
                    errorMessage = "Reps must be at least 1",
                    restSecondsLeft = 75,
                ),
                onBack = {},
                onWeightChange = {},
                onRepsChange = {},
                onSave = {},
                onStartRest = {},
                onStopRest = {},
            )
        }
    }
}
