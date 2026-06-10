package com.planner.daily.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "piggy_banks")
data class PiggyBankEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val colorArgb: Long,
    val iconName: String,
    val description: String = "",
    val sortOrder: Int = 0
)
