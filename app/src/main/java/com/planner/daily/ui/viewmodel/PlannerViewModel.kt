package com.planner.daily.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.planner.daily.data.AppThemeMode
import com.planner.daily.data.PlannerRepository
import com.planner.daily.data.PreferencesManager
import com.planner.daily.data.entity.*
import com.planner.daily.export.DataExporter
import com.planner.daily.reminder.ReminderScheduler
import com.planner.daily.util.DateUtils
import com.planner.daily.widget.WidgetUpdateHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlannerViewModel(
    private val repository: PlannerRepository,
    private val preferences: PreferencesManager,
    private val reminderScheduler: ReminderScheduler,
    private val dataExporter: DataExporter,
    private val appContext: Context
) : ViewModel() {

    val agreementAccepted = preferences.agreementAccepted.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val themeMode = preferences.themeMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppThemeMode.LIGHT)
    val categories = repository.observeCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks = repository.observeTasks().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notes = repository.observeNotes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val piggyBanks = repository.observePiggyBanks().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDate = MutableStateFlow(DateUtils.todayEpochDay())
    val selectedDate = _selectedDate.asStateFlow()
    val tasksForSelectedDate = _selectedDate.flatMapLatest { repository.observeTasksByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _shareExport = MutableSharedFlow<Intent>()
    val shareExport = _shareExport.asSharedFlow()

    fun selectDate(d: Long) { _selectedDate.value = d }
    fun acceptAgreement() { viewModelScope.launch { preferences.setAgreementAccepted(true) } }
    fun setThemeMode(m: AppThemeMode) { viewModelScope.launch { preferences.setThemeMode(m) } }
    fun saveCategory(c: CategoryEntity) { viewModelScope.launch { repository.saveCategory(c) } }
    fun deleteCategory(c: CategoryEntity) { viewModelScope.launch { repository.deleteCategory(c) } }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            val saved = task.copy(id = repository.saveTask(task))
            updateReminder(saved)
            WidgetUpdateHelper.updateAll(appContext)
        }
    }

    fun toggleTaskComplete(task: TaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.saveTask(updated)
            updateReminder(updated)
            WidgetUpdateHelper.updateAll(appContext)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            reminderScheduler.cancel(task.id)
            repository.deleteTask(task)
            WidgetUpdateHelper.updateAll(appContext)
        }
    }

    fun saveNote(n: NoteEntity) { viewModelScope.launch { repository.saveNote(n.copy(updatedAt = System.currentTimeMillis())) } }
    fun deleteNote(n: NoteEntity) { viewModelScope.launch { repository.deleteNote(n) } }
    fun savePiggyBank(b: PiggyBankEntity) { viewModelScope.launch { repository.savePiggyBank(b) } }
    fun deletePiggyBank(b: PiggyBankEntity) { viewModelScope.launch { repository.deletePiggyBank(b) } }
    fun addToPiggyBank(id: Long, amount: Double) { viewModelScope.launch { repository.addToPiggyBank(id, amount) } }
    fun exportData() { viewModelScope.launch { _shareExport.emit(dataExporter.exportAndShare()) } }

    private fun updateReminder(task: TaskEntity) {
        if (task.reminderEnabled && !task.isCompleted) reminderScheduler.schedule(task)
        else reminderScheduler.cancel(task.id)
    }

    class Factory(
        private val repo: PlannerRepository, private val prefs: PreferencesManager,
        private val scheduler: ReminderScheduler, private val exporter: DataExporter, private val ctx: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>) = PlannerViewModel(repo, prefs, scheduler, exporter, ctx) as T
    }
}
