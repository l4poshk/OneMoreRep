package com.onemorerep.core.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

// WorkManager runs this in the background at the scheduled time, even if the app is closed.
class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {

    override fun doWork(): Result {
        showReminderNotification(applicationContext)
        return Result.success()
    }
}
