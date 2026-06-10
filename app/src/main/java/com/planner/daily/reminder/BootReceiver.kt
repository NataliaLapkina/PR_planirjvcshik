package com.planner.daily.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.planner.daily.data.AppDatabase
import com.planner.daily.widget.WidgetUpdateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler(context).rescheduleAll(AppDatabase.getInstance(context).taskDao().getActiveReminders())
                WidgetUpdateHelper.updateAll(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
