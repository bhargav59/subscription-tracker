package com.subtracker.app.worker

import android.content.Context
import androidx.work.*
import com.subtracker.app.data.db.AppDatabase
import com.subtracker.app.util.NotificationHelper
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker that checks for upcoming bills and sends notifications.
 * Runs daily even when the app is killed, as required by the PRD.
 * Notifies 3 days before a bill is due.
 */
class NotificationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.getDatabase(applicationContext)
            val dao = db.subscriptionDao()

            // Check bills due in the next 3 days
            val now = Calendar.getInstance()
            val threeDaysLater = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 3)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }

            val upcomingSubs = dao.getDueBetween(
                now.timeInMillis,
                threeDaysLater.timeInMillis
            )

            // Show a notification for each upcoming subscription
            upcomingSubs.forEach { entity ->
                val sub = entity.toDomain()
                val dueDate = Calendar.getInstance().apply { timeInMillis = sub.nextDueDate }
                val today = Calendar.getInstance()

                val daysUntil = ((dueDate.timeInMillis - today.timeInMillis) /
                        (1000 * 60 * 60 * 24)).toInt()

                NotificationHelper.showBillReminder(
                    context = applicationContext,
                    subscriptionName = sub.name,
                    daysUntilDue = daysUntil.coerceAtLeast(0),
                    notificationId = sub.id.toInt()
                )
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "bill_notification_check"

        /**
         * Schedule daily notification checks using WorkManager.
         * Uses PeriodicWorkRequest to run every 24 hours.
         * Works even when the app is killed.
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
                24, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }

        /**
         * Cancel scheduled notification checks.
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
