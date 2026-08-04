package com.andersonps.cashly.presentation.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.andersonps.cashly.MainActivity
import com.andersonps.cashly.R

object NotificationHelper {
    private const val CHANNEL_ID = "daily_reminders_v2"
    private const val NOTIFICATION_ID_MORNING = 1001
    private const val NOTIFICATION_ID_AFTERNOON = 1002
    private const val NOTIFICATION_ID_EVENING = 1003

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.notification_channel_name)
            val descriptionText = context.getString(R.string.notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            
            val soundUri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://" + context.packageName + "/" + R.raw.cashsound)
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                setSound(soundUri, audioAttributes)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showMorningNotification(context: Context) {
        showNotification(
            context,
            NOTIFICATION_ID_MORNING,
            context.getString(R.string.notification_morning_title),
            context.getString(R.string.notification_morning_body),
            showAction = true
        )
    }

    fun showAfternoonNotification(context: Context) {
        showNotification(
            context,
            NOTIFICATION_ID_AFTERNOON,
            context.getString(R.string.notification_afternoon_title),
            context.getString(R.string.notification_afternoon_body),
            showAction = true
        )
    }

    fun showEveningNotification(context: Context) {
        showNotification(
            context,
            NOTIFICATION_ID_EVENING,
            context.getString(R.string.notification_evening_title),
            context.getString(R.string.notification_evening_body),
            showAction = true
        )
    }

    fun showBudgetAlert(context: Context, categoryName: String, percent: Int) {
        showNotification(
            context,
            categoryName.hashCode(),
            context.getString(R.string.notification_budget_alert_title),
            context.getString(R.string.notification_budget_alert_body, percent, categoryName)
        )
    }

    private fun showNotification(
        context: Context, 
        id: Int, 
        title: String, 
        content: String,
        showAction: Boolean = false
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://" + context.packageName + "/" + R.raw.cashsound)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Using foreground icon as fallback
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setSound(soundUri)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (showAction) {
            val addExpenseIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("cashly://add_transaction?type=EXPENSE"),
                context,
                MainActivity::class.java
            )
            val addExpensePendingIntent = PendingIntent.getActivity(
                context, 1, addExpenseIntent, PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                R.drawable.ic_launcher_foreground,
                context.getString(R.string.notification_add_expense),
                addExpensePendingIntent
            )
        }

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(id, builder.build())
            } catch (e: SecurityException) {
                // Handle missing permission
            }
        }
    }
}
