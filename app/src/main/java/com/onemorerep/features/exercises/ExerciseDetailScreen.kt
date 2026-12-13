package com.onemorerep.features.exercises

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.onemorerep.R
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.core.ui.ScreenHeader
import com.onemorerep.data.local.ExerciseEntity

@Composable
fun ExerciseDetailRoute(
    onBack: () -> Unit,
    viewModel: ExerciseDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExerciseDetailScreen(uiState = uiState, onBack = onBack)
}

@Composable
fun ExerciseDetailScreen(uiState: ExerciseDetailUiState, onBack: () -> Unit) {
    val exercise = uiState.exercise
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = exercise?.name ?: "Exercise", onBack = onBack)
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            exercise == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Exercise not found.")
            }
            else -> ExerciseDetailContent(exercise, uiState.progress)
        }
    }
}

@Composable
private fun ExerciseDetailContent(exercise: ExerciseEntity, progress: List<ProgressPoint>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = exercise.imageUrl,
            contentDescription = "Image of ${exercise.name}",
            placeholder = painterResource(R.drawable.ic_image_placeholder),
            error = painterResource(R.drawable.ic_broken_image),
            fallback = painterResource(R.drawable.ic_broken_image),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        if (exercise.imageAuthor != null) {
            Text(
                text = "Image: ${exercise.imageAuthor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LabeledText(label = "Category", text = exercise.category)
        // Some wger exercises have no muscles or description; say so instead of leaving a gap.
        LabeledText(label = "Muscles", text = exercise.muscles.ifBlank { "No muscles listed" })
        if (exercise.description.isNotBlank()) {
            ExpandableDescription(exercise.description)
        } else {
            LabeledText(label = "Description", text = "No description available")
        }
        ProgressChart(points = progress, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun LabeledText(label: String, text: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

// Shows the first lines of the description; "Show more" expands it with an animation.
@Composable
private fun ExpandableDescription(description: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var isCutOff by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.animateContentSize()) {
        Text("Description", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_LINES,
            // The text tells us whether it was cut off, so we know if the button is needed.
            onTextLayout = { result -> if (!expanded) isCutOff = result.hasVisualOverflow },
        )
        if (expanded || isCutOff) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Show less" else "Show more")
            }
        }
    }
}

private const val COLLAPSED_LINES = 4

@Preview(showBackground = true)
@Composable
fun ExerciseDetailPreview() {
    OneMoreRepTheme {
        Surface {
            ExerciseDetailScreen(
                uiState = ExerciseDetailUiState(
                    exercise = ExerciseEntity(
                        id = 1,
                        name = "Bench Press",
                        description = "Lie on the bench.\nLower the bar to your chest.\nPush it back up.",
                        category = "Chest",
                        muscles = "Pectoralis major, Triceps",
                        imageUrl = null,
                        imageAuthor = "wger",
                        fetchedAt = 0,
                    ),
                    progress = listOf(
                        ProgressPoint(workoutId = 1, date = 1_765_000_000_000, maxWeightKg = 60.0),
                        ProgressPoint(workoutId = 2, date = 1_765_300_000_000, maxWeightKg = 62.5),
                        ProgressPoint(workoutId = 3, date = 1_765_560_000_000, maxWeightKg = 70.0),
                    ),
                    isLoading = false,
                ),
                onBack = {},
            )
        }
    }
}
