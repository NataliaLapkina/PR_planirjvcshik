package com.planner.daily

import android.app.Application
import com.planner.daily.data.AppDatabase
import com.planner.daily.data.PlannerRepository
import com.planner.daily.data.PreferencesManager
import com.planner.daily.export.DataExporter
import com.planner.daily.notification.NotificationHelper
import com.planner.daily.reminder.ReminderScheduler

class PlannerApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy {
        PlannerRepository(database.categoryDao(), database.taskDao(), database.noteDao(), database.piggyBankDao())
    }
    val preferences by lazy { PreferencesManager(this) }
    val reminderScheduler by lazy { ReminderScheduler(this) }
    val dataExporter by lazy { DataExporter(this, repository) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
