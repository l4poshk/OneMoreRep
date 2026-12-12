package com.onemorerep.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.onemorerep.core.theme.OneMoreRepTheme

// Temporary screen: a route shows this until its real screen is built in a later task.
@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Preview(name = "Light", showBackground = true)
@Composable
fun PlaceholderScreenLightPreview() {
    OneMoreRepTheme(darkTheme = false) {
        Surface { PlaceholderScreen(title = "Settings") }
    }
}

@Preview(name = "Dark", showBackground = true)
@Composable
fun PlaceholderScreenDarkPreview() {
    OneMoreRepTheme(darkTheme = true) {
        Surface { PlaceholderScreen(title = "Settings") }
    }
}
