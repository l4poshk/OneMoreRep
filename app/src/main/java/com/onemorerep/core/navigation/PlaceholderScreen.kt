package com.onemorerep.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.onemorerep.core.theme.OneMoreRepTheme

// Temporary screen: each route shows this until its real screen is built in a later task.
// The "Open details" button only exists to check that each tab keeps its own back stack.
@Composable
fun PlaceholderScreen(
    title: String,
    onOpenDetails: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        if (onOpenDetails != null) {
            Button(onClick = onOpenDetails) {
                Text("Open details")
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Composable
fun PlaceholderScreenLightPreview() {
    OneMoreRepTheme(darkTheme = false) {
        Surface { PlaceholderScreen(title = "Workouts", onOpenDetails = {}) }
    }
}

@Preview(name = "Dark", showBackground = true)
@Composable
fun PlaceholderScreenDarkPreview() {
    OneMoreRepTheme(darkTheme = true) {
        Surface { PlaceholderScreen(title = "Workouts", onOpenDetails = {}) }
    }
}
