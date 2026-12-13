package com.onemorerep.features.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.onemorerep.core.notifications.TEST_REMINDER_DELAY_SECONDS
import com.onemorerep.core.notifications.hasNotificationPermission
import com.onemorerep.core.theme.OneMoreRepTheme
import com.onemorerep.core.ui.ScreenHeader
import com.onemorerep.data.repository.AppSettings
import com.onemorerep.data.repository.ThemeMode

@Composable
fun SettingsRoute(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionDenied by rememberSaveable { mutableStateOf(false) }

    // Android 13+ shows the system "Allow notifications?" dialog; we get the answer here.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        if (granted) viewModel.onReminderEnabledChange(true)
    }

    SettingsScreen(
        uiState = uiState,
        permissionDenied = permissionDenied,
        onThemeSelected = viewModel::onThemeSelected,
        onReminderEnabledChange = { enabled ->
            val needsPermission = enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !hasNotificationPermission(context)
            if (needsPermission) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onReminderEnabledChange(enabled)
            }
        },
        onReminderTimeChange = viewModel::onReminderTimeChange,
        onTestReminder = viewModel::sendTestReminder,
    )
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    permissionDenied: Boolean,
    onThemeSelected: (ThemeMode) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onTestReminder: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Settings")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
        ) {
            SectionTitle("Theme")
            ThemeOptions(selected = uiState.settings.themeMode, onSelected = onThemeSelected)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SectionTitle("Workout reminder")
            ReminderSection(
                settings = uiState.settings,
                permissionDenied = permissionDenied,
                onEnabledChange = onReminderEnabledChange,
                onTimeChange = onReminderTimeChange,
                onTestReminder = onTestReminder,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { heading() },
    )
}

// Radio buttons; the whole row is clickable, so TalkBack reads "Dark, radio button, selected".
@Composable
private fun ThemeOptions(selected: ThemeMode, onSelected: (ThemeMode) -> Unit) {
    Column(modifier = Modifier.selectableGroup()) {
        ThemeMode.entries.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = mode == selected, onClick = { onSelected(mode) }, role = Role.RadioButton)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = mode == selected, onClick = null)
                Text(themeLabel(mode), modifier = Modifier.padding(start = 16.dp))
            }
        }
    }
}

private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "Same as system"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}

@Composable
private fun ReminderSection(
    settings: AppSettings,
    permissionDenied: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    onTestReminder: () -> Unit,
) {
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val timeText = formatReminderTime(settings.reminderHour, settings.reminderMinute)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = settings.reminderEnabled, onValueChange = onEnabledChange, role = Role.Switch)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Remind me to train every day", modifier = Modifier.weight(1f))
        Switch(checked = settings.reminderEnabled, onCheckedChange = null)
    }
    if (permissionDenied) {
        Text(
            text = "Notifications are blocked. Allow them in the phone settings to get reminders.",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(onClick = { showTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Reminder time: $timeText")
        }
        OutlinedButton(onClick = onTestReminder, modifier = Modifier.fillMaxWidth()) {
            Text("Send a test reminder in $TEST_REMINDER_DELAY_SECONDS s")
        }
    }

    if (showTimePicker) {
        ReminderTimeDialog(
            hour = settings.reminderHour,
            minute = settings.reminderMinute,
            onConfirm = { hour, minute ->
                showTimePicker = false
                onTimeChange(hour, minute)
            },
            onDismiss = { showTimePicker = false },
        )
    }
}

@Composable
private fun ReminderTimeDialog(
    hour: Int,
    minute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reminder time") },
        text = { TimePicker(state = state) },
        confirmButton = { TextButton(onClick = { onConfirm(state.hour, state.minute) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

// 18, 5 -> "18:05"
fun formatReminderTime(hour: Int, minute: Int): String =
    "%02d:%02d".format(hour, minute)

@Preview(showBackground = true)
@Composable
fun SettingsPreview() {
    OneMoreRepTheme {
        Surface {
            SettingsScreen(
                uiState = SettingsUiState(
                    settings = AppSettings(themeMode = ThemeMode.DARK, reminderEnabled = true),
                    isLoading = false,
                ),
                permissionDenied = false,
                onThemeSelected = {},
                onReminderEnabledChange = {},
                onReminderTimeChange = { _, _ -> },
                onTestReminder = {},
            )
        }
    }
}
