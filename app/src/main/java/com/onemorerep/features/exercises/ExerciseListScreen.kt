package com.onemorerep.features.exercises

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.onemorerep.R
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.core.ui.ScreenHeader
import com.onemorerep.data.local.ExerciseEntity
import com.onemorerep.features.workouts.filterExercises

@Composable
fun ExerciseListRoute(
    onExerciseClick: (Long) -> Unit,
    viewModel: ExerciseListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExerciseListScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onExerciseClick = onExerciseClick,
    )
}

@Composable
fun ExerciseListScreen(
    uiState: ExerciseListUiState,
    onRefresh: () -> Unit,
    onExerciseClick: (Long) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Exercises") {
            IconButton(onClick = onRefresh, enabled = !uiState.isLoading) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh catalog")
            }
        }

        when {
            // Data: show the cached list, even if the last refresh failed.
            uiState.exercises.isNotEmpty() -> {
                if (uiState.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (uiState.errorMessage != null) {
                    RefreshErrorBanner(message = uiState.errorMessage, onRetry = onRefresh)
                }
                SearchableExerciseList(exercises = uiState.exercises, onExerciseClick = onExerciseClick)
            }
            // Loading: first download, nothing cached yet.
            uiState.isLoading -> CenteredContent { CircularProgressIndicator() }
            // Error: download failed and there is nothing cached.
            uiState.errorMessage != null -> CenteredContent {
                Text(uiState.errorMessage, style = MaterialTheme.typography.bodyLarge)
                Button(onClick = onRefresh) { Text("Retry") }
            }
            // Empty: download worked but returned nothing.
            else -> CenteredContent {
                Text("No exercises yet.", style = MaterialTheme.typography.bodyLarge)
                Button(onClick = onRefresh) { Text("Refresh") }
            }
        }
    }
}

// Search field + list. Filters the cached catalog by name, the same way as the exercise picker.
@Composable
private fun SearchableExerciseList(
    exercises: List<ExerciseEntity>,
    onExerciseClick: (Long) -> Unit,
) {
    // The search text is simple UI state; rememberSaveable keeps it on rotation.
    var query by rememberSaveable { mutableStateOf("") }
    val shownExercises = filterExercises(exercises, query)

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
    if (shownExercises.isEmpty()) {
        CenteredContent {
            Text("No exercises match \"$query\".", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        ExerciseList(exercises = shownExercises, onExerciseClick = onExerciseClick)
    }
}

@Composable
private fun ExerciseList(
    exercises: List<ExerciseEntity>,
    onExerciseClick: (Long) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(exercises, key = { it.id }) { exercise ->
            ExerciseRow(exercise = exercise, onClick = { onExerciseClick(exercise.id) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun ExerciseRow(exercise: ExerciseEntity, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // TalkBack: "Bench Press, Chest. Double-tap to open details".
            .clickable(onClickLabel = "open details", onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = exercise.imageUrl,
            // Decorative here: the name is right next to it. The details screen describes the image.
            contentDescription = null,
            placeholder = painterResource(R.drawable.ic_image_placeholder),
            error = painterResource(R.drawable.ic_broken_image),
            fallback = painterResource(R.drawable.ic_broken_image), // exercise has no image
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = listOf(exercise.category, exercise.muscles)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RefreshErrorBanner(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$message Showing saved exercises.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
private fun CenteredContent(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            content()
        }
    }
}

private val previewExercises = listOf(
    ExerciseEntity(1, "Bench Press", "", "Chest", "Pectoralis major", null, null, 0),
    ExerciseEntity(2, "Squat", "", "Legs", "Quads, Glutes", null, null, 0),
)

@Preview(showBackground = true)
@Composable
fun ExerciseListDataPreview() {
    OneMoreRepTheme {
        Surface {
            ExerciseListScreen(
                uiState = ExerciseListUiState(exercises = previewExercises, isLoading = false),
                onRefresh = {},
                onExerciseClick = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExerciseListErrorPreview() {
    OneMoreRepTheme {
        Surface {
            ExerciseListScreen(
                uiState = ExerciseListUiState(isLoading = false, errorMessage = "Couldn't load exercises."),
                onRefresh = {},
                onExerciseClick = {},
            )
        }
    }
}
