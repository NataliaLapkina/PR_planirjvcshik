package com.planner.daily.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.planner.daily.MainActivity
import com.planner.daily.R
import com.planner.daily.data.AppDatabase
import com.planner.daily.util.DateUtils
import kotlinx.coroutines.runBlocking

class TasksWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateWidgets(context, manager, ids)
    }

    companion object {
        fun updateWidgets(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val today = DateUtils.todayEpochDay()
            val (tasks, total) = runBlocking {
                val dao = AppDatabase.getInstance(context).taskDao()
                dao.getActiveTasksForDate(today, 3) to dao.countActiveForDate(today)
            }
            val openApp = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.widget_tasks)
                views.setOnClickPendingIntent(R.id.widget_root, openApp)
                views.setTextViewText(R.id.widget_title, "Задачи на сегодня ($total)")
                val taskViews = listOf(R.id.widget_task1, R.id.widget_task2, R.id.widget_task3)
                taskViews.forEachIndexed { index, viewId ->
                    if (index < tasks.size) {
                        val t = tasks[index]
                        val time = t.timeMinutes?.let { " • ${DateUtils.formatTime(it)}" } ?: ""
                        views.setTextViewText(viewId, "• ${t.title}$time")
                        views.setViewVisibility(viewId, View.VISIBLE)
                    } else views.setViewVisibility(viewId, View.GONE)
                }
                if (tasks.isEmpty()) {
                    views.setViewVisibility(R.id.widget_task1, View.VISIBLE)
                    views.setTextViewText(R.id.widget_task1, "Нет активных задач")
                    views.setViewVisibility(R.id.widget_task2, View.GONE)
                    views.setViewVisibility(R.id.widget_task3, View.GONE)
                }
                val more = total - tasks.size
                if (more > 0) {
                    views.setViewVisibility(R.id.widget_more, View.VISIBLE)
                    views.setTextViewText(R.id.widget_more, "Ещё $more задач")
                } else views.setViewVisibility(R.id.widget_more, View.GONE)
                manager.updateAppWidget(id, views)
            }
        }
    }
}
