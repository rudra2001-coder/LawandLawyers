package com.rudra.lawandlawyers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import java.util.concurrent.TimeUnit

class BackupWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val backupManager = BackupManager(applicationContext)

            backupManager.performBackup()

            showBackupNotification(
                title = "Backup Complete",
                message = "Daily backup saved successfully"
            )

            Result.success()
        } catch (e: Exception) {
            showBackupNotification(
                title = "Backup Failed",
                message = "Could not complete daily backup: ${e.message}"
            )
            Result.retry()
        }
    }

    private fun showBackupNotification(title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) return
        }

        val channel = NotificationChannel(
            BackupManager.BACKUP_CHANNEL_ID,
            "Backup Notifications",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Notifications for automatic backup status"
        }
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, BackupManager.BACKUP_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(1001, notification)
    }

    companion object {
        fun schedule(context: Context) {
            val dailyRequest = PeriodicWorkRequestBuilder<BackupWorker>(
                1, TimeUnit.DAYS
            ).setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "daily_backup",
                ExistingPeriodicWorkPolicy.KEEP,
                dailyRequest
            )
        }

        fun runOnceNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<BackupWorker>()
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "backup_now",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
