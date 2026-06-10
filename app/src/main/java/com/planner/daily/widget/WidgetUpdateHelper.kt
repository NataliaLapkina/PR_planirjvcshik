package com.planner.daily.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context

object WidgetUpdateHelper {
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, TasksWidgetProvider::class.java))
        if (ids.isNotEmpty()) TasksWidgetProvider.updateWidgets(context, manager, ids)
    }
}
