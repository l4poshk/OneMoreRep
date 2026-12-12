package com.onemorerep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OneMoreRepTheme {
                PlaceholderScreen()
            }
        }
    }
}

// Temporary screen until navigation is added.
@Composable
fun PlaceholderScreen() {
    Surface(modifier = Modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "OneMoreRep",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Composable
fun PlaceholderScreenLightPreview() {
    OneMoreRepTheme(darkTheme = false) {
        PlaceholderScreen()
    }
}

@Preview(name = "Dark", showBackground = true)
@Composable
fun PlaceholderScreenDarkPreview() {
    OneMoreRepTheme(darkTheme = true) {
        PlaceholderScreen()
    }
}
