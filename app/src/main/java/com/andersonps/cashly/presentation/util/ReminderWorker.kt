package com.andersonps.cashly.presentation.util

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val type = inputData.getString("type") ?: return Result.failure()
        
        when (type) {
            "MORNING" -> NotificationHelper.showMorningNotification(applicationContext)
            "AFTERNOON" -> NotificationHelper.showAfternoonNotification(applicationContext)
            "EVENING" -> NotificationHelper.showEveningNotification(applicationContext)
        }

        // Schedule next occurrence
        scheduleNext(applicationContext, type)

        return Result.success()
    }

    companion object {
        fun scheduleAll(context: Context) {
            scheduleNext(context, "MORNING")
            scheduleNext(context, "AFTERNOON")
            scheduleNext(context, "EVENING")
        }

        fun cancelAll(context: Context) {
            WorkManager.getInstance(context).cancelAllWorkByTag("reminder_MORNING")
            WorkManager.getInstance(context).cancelAllWorkByTag("reminder_AFTERNOON")
            WorkManager.getInstance(context).cancelAllWorkByTag("reminder_EVENING")
        }

        private fun scheduleNext(context: Context, type: String) {
            val targetHour = when (type) {
                "MORNING" -> 9
                "AFTERNOON" -> 14
                "EVENING" -> 20
                else -> return
            }

            val calendar = Calendar.getInstance()
            val now = calendar.timeInMillis
            
            calendar.set(Calendar.HOUR_OF_DAY, targetHour)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            
            if (calendar.timeInMillis <= now) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            
            val delay = calendar.timeInMillis - now
            
            val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("type" to type))
                .addTag("reminder_$type")
                .build()
                
            WorkManager.getInstance(context).enqueueUniqueWork(
                "reminder_$type",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
}
