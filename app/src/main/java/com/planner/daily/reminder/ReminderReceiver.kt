package com.planner.daily.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.planner.daily.data.AppDatabase
import com.planner.daily.notification.NotificationHelper
import com.planner.daily.widget.WidgetUpdateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId < 0) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val task = AppDatabase.getInstance(context).taskDao().getById(taskId)
                if (task != null && !task.isCompleted) {
                    NotificationHelper.showTaskReminder(context, task.id, task.title, task.description)
                }
                WidgetUpdateHelper.updateAll(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_TASK_ID = "task_id"
    }
}
