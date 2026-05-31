package com.rudra.lawandlawyers.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.rudra.lawandlawyers.LawDatabaseHolder
import com.rudra.lawandlawyers.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class TodayHearingsWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                ComponentName(context, TodayHearingsWidget::class.java)
            )
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        const val ACTION_WIDGET_UPDATE = "com.rudra.lawandlawyers.UPDATE_WIDGET"

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.app_widget)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = LawDatabaseHolder.getDatabase(context)
                    val cal = java.util.Calendar.getInstance().apply {
                        set(java.util.Calendar.HOUR_OF_DAY, 0)
                        set(java.util.Calendar.MINUTE, 0)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }
                    val startOfDay = cal.timeInMillis
                    cal.add(java.util.Calendar.DAY_OF_MONTH, 1)
                    val endOfDay = cal.timeInMillis

                    val todayHearings = db.hearingDao().getTodayHearings(startOfDay, endOfDay)
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

                    withContext(Dispatchers.Main) {
                        if (todayHearings.isEmpty()) {
                            views.setTextViewText(R.id.widget_empty, "No hearings today")
                            views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
                            views.setViewVisibility(R.id.widget_hearing1, View.GONE)
                            views.setViewVisibility(R.id.widget_hearing2, View.GONE)
                            views.setViewVisibility(R.id.widget_hearing3, View.GONE)
                            views.setTextViewText(R.id.widget_footer, "")
                        } else {
                            views.setViewVisibility(R.id.widget_empty, View.GONE)
                            val maxShow = todayHearings.size.coerceAtMost(3)
                            val hearingIds = listOf(R.id.widget_hearing1, R.id.widget_hearing2, R.id.widget_hearing3)

                            for (i in 0 until 3) {
                                if (i < maxShow) {
                                    val hearing = todayHearings[i]
                                    val time = hearing.time ?: timeFormat.format(Date(hearing.date))
                                    views.setTextViewText(
                                        hearingIds[i],
                                        "${time}  ${hearing.venue}"
                                    )
                                    views.setViewVisibility(hearingIds[i], View.VISIBLE)
                                } else {
                                    views.setViewVisibility(hearingIds[i], View.GONE)
                                }
                            }

                            val total = todayHearings.size
                            views.setTextViewText(
                                R.id.widget_footer,
                                if (total > 3) "+${total - 3} more hearings today" else "$total hearing${if (total > 1) "s" else ""} today"
                            )
                        }

                        val intent = Intent(context, com.rudra.lawandlawyers.MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        val pendingIntent = android.app.PendingIntent.getActivity(
                            context, 0, intent,
                            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)

                        appWidgetManager.updateAppWidget(appWidgetId, views)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        views.setTextViewText(R.id.widget_title, "Today's Hearings")
                        views.setTextViewText(R.id.widget_empty, "Tap to open app")
                        views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
                        views.setViewVisibility(R.id.widget_hearing1, View.GONE)
                        views.setViewVisibility(R.id.widget_hearing2, View.GONE)
                        views.setViewVisibility(R.id.widget_hearing3, View.GONE)
                        views.setTextViewText(R.id.widget_footer, "")

                        appWidgetManager.updateAppWidget(appWidgetId, views)
                    }
                }
            }
        }
    }
}
