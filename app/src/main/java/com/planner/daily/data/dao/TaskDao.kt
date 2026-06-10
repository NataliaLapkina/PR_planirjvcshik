package com.planner.daily.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.planner.daily.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE dateEpochDay = :epochDay ORDER BY timeMinutes IS NULL, timeMinutes ASC, createdAt DESC")
    fun observeByDate(epochDay: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY dateEpochDay DESC, timeMinutes IS NULL, timeMinutes ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE reminderEnabled = 1 AND isCompleted = 0")
    suspend fun getActiveReminders(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE dateEpochDay = :epochDay AND isCompleted = 0 ORDER BY timeMinutes IS NULL, timeMinutes ASC LIMIT :limit")
    suspend fun getActiveTasksForDate(epochDay: Long, limit: Int): List<TaskEntity>

    @Query("SELECT COUNT(*) FROM tasks WHERE dateEpochDay = :epochDay AND isCompleted = 0")
    suspend fun countActiveForDate(epochDay: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)
}
