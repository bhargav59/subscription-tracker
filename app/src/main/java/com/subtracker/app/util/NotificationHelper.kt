package com.subtracker.app.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.subtracker.app.R

/**
 * Helper for creating and showing bill reminder notifications.
 * Creates notification channel on Android O+ as required.
 */
object NotificationHelper {

    private const val CHANNEL_ID = "bill_reminders"
    private const val CHANNEL_NAME = "Bill Reminders"

    /**
     * Create the notification channel (required for Android 8.0+).
     * Safe to call multiple times.
     */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Show a notification for an upcoming subscription bill.
     * @param context Android context
     * @param subscriptionName Name of the subscription
     * @param daysUntilDue Number of days until due (0 = today)
     * @param notificationId Unique ID for this notification
     */
    fun showBillReminder(
        context: Context,
        subscriptionName: String,
        daysUntilDue: Int,
        notificationId: Int
    ) {
        // Check notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) return
        }

        val message = if (daysUntilDue == 0) {
            context.getString(R.string.notification_due_today, subscriptionName)
        } else {
            context.getString(R.string.notification_due_in_days, subscriptionName, daysUntilDue)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    /**
     * Check if notification permission is granted.
     */
    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
