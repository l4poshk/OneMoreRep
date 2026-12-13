package com.onemorerep.core.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val DAILY_REMINDER_WORK = "daily_workout_reminder"
const val TEST_REMINDER_DELAY_SECONDS = 10L

// How long to wait from now until the next hour:minute (today, or tomorrow if it has passed).
fun delayUntilNextReminder(now: LocalDateTime, hour: Int, minute: Int): Duration {
    var next = now.toLocalDate().atTime(LocalTime.of(hour, minute))
    if (!next.isAfter(now)) next = next.plusDays(1)
    return Duration.between(now, next)
}

// Talks to WorkManager. Used by SettingsViewModel when the reminder is turned on/off or its time changes.
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val workManager = WorkManager.getInstance(context)

    // Unique work: scheduling again replaces the old reminder instead of adding a second one.
    // The system may deliver it a bit late (battery saving) - that's expected.
    fun scheduleDaily(hour: Int, minute: Int) {
        val delay = delayUntilNextReminder(LocalDateTime.now(), hour, minute)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(DAILY_REMINDER_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancelDaily() {
        workManager.cancelUniqueWork(DAILY_REMINDER_WORK)
    }

    // For the demo: the same notification in a few seconds.
    fun scheduleTest() {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(TEST_REMINDER_DELAY_SECONDS, TimeUnit.SECONDS)
            .build()
        workManager.enqueue(request)
    }
}
