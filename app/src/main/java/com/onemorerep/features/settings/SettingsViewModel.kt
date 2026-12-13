package com.onemorerep.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemorerep.core.notifications.ReminderScheduler
import com.onemorerep.data.repository.AppSettings
import com.onemorerep.data.repository.SettingsRepository
import com.onemorerep.data.repository.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.observeSettings()
        .map { SettingsUiState(settings = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    // Saved to DataStore; MainActivity observes the same value and recolors the app at once.
    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    // The screen calls this with true only after the notification permission was granted.
    fun onReminderEnabledChange(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setReminderEnabled(enabled)
            val settings = settingsRepository.observeSettings().first()
            if (enabled) {
                reminderScheduler.scheduleDaily(settings.reminderHour, settings.reminderMinute)
            } else {
                reminderScheduler.cancelDaily()
            }
        }
    }

    fun onReminderTimeChange(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setReminderTime(hour, minute)
            // Reschedule only if the reminder is on; otherwise the time is just remembered.
            if (settingsRepository.observeSettings().first().reminderEnabled) {
                reminderScheduler.scheduleDaily(hour, minute)
            }
        }
    }

    fun sendTestReminder() {
        reminderScheduler.scheduleTest()
    }
}
