package com.planner.daily.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.planner.daily.data.entity.PiggyBankEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PiggyBankDao {
    @Query("SELECT * FROM piggy_banks ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<PiggyBankEntity>>

    @Query("SELECT * FROM piggy_banks WHERE id = :id")
    suspend fun getById(id: Long): PiggyBankEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(piggyBank: PiggyBankEntity): Long

    @Update
    suspend fun update(piggyBank: PiggyBankEntity)

    @Delete
    suspend fun delete(piggyBank: PiggyBankEntity)

    @Query("SELECT COUNT(*) FROM piggy_banks")
    suspend fun count(): Int
}
