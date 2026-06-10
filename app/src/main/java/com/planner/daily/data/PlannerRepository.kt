package com.planner.daily.data

import com.planner.daily.data.dao.CategoryDao
import com.planner.daily.data.dao.NoteDao
import com.planner.daily.data.dao.PiggyBankDao
import com.planner.daily.data.dao.TaskDao
import com.planner.daily.data.entity.CategoryEntity
import com.planner.daily.data.entity.NoteEntity
import com.planner.daily.data.entity.PiggyBankEntity
import com.planner.daily.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

class PlannerRepository(
    private val categoryDao: CategoryDao,
    private val taskDao: TaskDao,
    private val noteDao: NoteDao,
    private val piggyBankDao: PiggyBankDao
) {
    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()
    fun observeTasks(): Flow<List<TaskEntity>> = taskDao.observeAll()
    fun observeTasksByDate(epochDay: Long): Flow<List<TaskEntity>> = taskDao.observeByDate(epochDay)
    fun observeNotes(): Flow<List<NoteEntity>> = noteDao.observeAll()
    fun observePiggyBanks(): Flow<List<PiggyBankEntity>> = piggyBankDao.observeAll()

    suspend fun saveCategory(category: CategoryEntity) {
        if (category.id == 0L) categoryDao.insert(category) else categoryDao.update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.delete(category)

    suspend fun saveTask(task: TaskEntity): Long {
        return if (task.id == 0L) taskDao.insert(task) else { taskDao.update(task); task.id }
    }

    suspend fun deleteTask(task: TaskEntity) = taskDao.delete(task)
    suspend fun getActiveReminders() = taskDao.getActiveReminders()
    suspend fun getActiveTasksForDate(epochDay: Long, limit: Int = 3) = taskDao.getActiveTasksForDate(epochDay, limit)
    suspend fun countActiveTasksForDate(epochDay: Long) = taskDao.countActiveForDate(epochDay)

    suspend fun saveNote(note: NoteEntity) {
        if (note.id == 0L) noteDao.insert(note) else noteDao.update(note)
    }

    suspend fun deleteNote(note: NoteEntity) = noteDao.delete(note)

    suspend fun savePiggyBank(piggyBank: PiggyBankEntity) {
        if (piggyBank.id == 0L) piggyBankDao.insert(piggyBank) else piggyBankDao.update(piggyBank)
    }

    suspend fun deletePiggyBank(piggyBank: PiggyBankEntity) = piggyBankDao.delete(piggyBank)

    suspend fun addToPiggyBank(id: Long, amount: Double) {
        val bank = piggyBankDao.getById(id) ?: return
        piggyBankDao.update(bank.copy(currentAmount = (bank.currentAmount + amount).coerceAtLeast(0.0)))
    }
}
