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
import com.rudra.lawandlawyers.data.local.LawDatabase
import java.util.*
import java.util.concurrent.TimeUnit

class NotificationHelper(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "law_notifications"
        const val CHANNEL_NAME = "Law & Lawyers Notifications"
    }

    fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for hearings, follow-ups, and overdue steps"
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    fun showNotification(title: String, message: String, caseId: Long? = null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            caseId?.let { putExtra("caseId", it) }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(Random().nextInt(), notification)
    }
}

class NotificationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val db = LawDatabaseHolder.getDatabase(applicationContext)
            val notificationHelper = NotificationHelper(applicationContext)
            notificationHelper.createNotificationChannel()

            val now = System.currentTimeMillis()
            val calendar = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val endOfDay = calendar.timeInMillis

            val todayHearings = db.hearingDao().getTodayHearings(startOfDay, endOfDay)
            todayHearings.forEach { hearing ->
                notificationHelper.showNotification(
                    "Hearing Today",
                    "${hearing.venue} at ${hearing.time}",
                    hearing.caseId
                )
            }

            val overdueFollowUps = db.followUpDao().getOverdueFollowUps(now)
            overdueFollowUps.forEach { followUp ->
                notificationHelper.showNotification(
                    "Overdue Follow-up",
                    followUp.title,
                    followUp.caseId
                )
            }

            val overdueSteps = db.caseProcedureStepDao().getAllOverdueSteps(now)
            overdueSteps.forEach { step ->
                notificationHelper.showNotification(
                    "Overdue Step",
                    step.stepTitle,
                    step.caseId
                )
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<NotificationWorker>(
                6, TimeUnit.HOURS
            ).setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "notification_check",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}

object LawDatabaseHolder {
    @Volatile
    private var instance: LawDatabase? = null

    fun getDatabase(context: Context): LawDatabase {
        return instance ?: synchronized(this) {
            instance ?: androidx.room.Room.databaseBuilder(
                context.applicationContext,
                LawDatabase::class.java,
                "law_and_lawyers.db"
            ).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
