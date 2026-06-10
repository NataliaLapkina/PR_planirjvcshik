package com.planner.daily.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.planner.daily.data.dao.CategoryDao
import com.planner.daily.data.dao.NoteDao
import com.planner.daily.data.dao.PiggyBankDao
import com.planner.daily.data.dao.TaskDao
import com.planner.daily.data.entity.CategoryEntity
import com.planner.daily.data.entity.NoteEntity
import com.planner.daily.data.entity.PiggyBankEntity
import com.planner.daily.data.entity.TaskEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CategoryEntity::class, TaskEntity::class, NoteEntity::class, PiggyBankEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun piggyBankDao(): PiggyBankDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, "planner_daily.db")
                .build()
                .also { database ->
                    CoroutineScope(Dispatchers.IO).launch { seedDefaults(database) }
                }
        }
    }
}

private suspend fun seedDefaults(database: AppDatabase) {
    if (database.categoryDao().count() == 0) {
        listOf(
            CategoryEntity(name = "Работа", colorArgb = 0xFF3B82F6, iconName = "work", sortOrder = 0),
            CategoryEntity(name = "Дом", colorArgb = 0xFF22C55E, iconName = "home", sortOrder = 1),
            CategoryEntity(name = "Здоровье", colorArgb = 0xFFEF4444, iconName = "favorite", sortOrder = 2),
            CategoryEntity(name = "Учёба", colorArgb = 0xFF8B5CF6, iconName = "school", sortOrder = 3),
            CategoryEntity(name = "Другое", colorArgb = 0xFF6B7280, iconName = "label", sortOrder = 4)
        ).forEach { database.categoryDao().insert(it) }
    }
    if (database.piggyBankDao().count() == 0) {
        listOf(
            PiggyBankEntity(name = "Отпуск", targetAmount = 100_000.0, colorArgb = 0xFF0EA5E9, iconName = "flight", description = "Накопления на поездку"),
            PiggyBankEntity(name = "Резерв", targetAmount = 50_000.0, colorArgb = 0xFFF59E0B, iconName = "savings", description = "Финансовая подушка", sortOrder = 1)
        ).forEach { database.piggyBankDao().insert(it) }
    }
}
