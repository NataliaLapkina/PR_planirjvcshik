package com.planner.daily.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.planner.daily.data.entity.TaskEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(task: TaskEntity) {
        if (!task.reminderEnabled || task.isCompleted || task.timeMinutes == null) {
            cancel(task.id)
            return
        }
        val triggerAt = taskToMillis(task) ?: return
        if (triggerAt <= System.currentTimeMillis()) {
            cancel(task.id)
            return
        }
        val pending = reminderPendingIntent(task.id)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancel(taskId: Long) = alarmManager.cancel(reminderPendingIntent(taskId))

    fun rescheduleAll(tasks: List<TaskEntity>) = tasks.forEach { schedule(it) }

    private fun reminderPendingIntent(taskId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(context, taskId.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        fun taskToMillis(task: TaskEntity): Long? {
            val timeMinutes = task.timeMinutes ?: return null
            val date = LocalDate.ofEpochDay(task.dateEpochDay)
            return LocalDateTime.of(date.year, date.month, date.dayOfMonth, timeMinutes / 60, timeMinutes % 60)
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
    }
}
