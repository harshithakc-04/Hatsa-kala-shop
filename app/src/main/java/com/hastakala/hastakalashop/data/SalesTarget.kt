package com.hastakala.hastakalashop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales_targets")
data class SalesTarget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetAmount: Double,
    val period: String,
    val startDate: String,
    val endDate: String,
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)