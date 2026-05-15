package com.hastakala.hastakalashop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemName: String,
    val color: String,
    val price: Double,
    val quantity: Int = 1,
    val timestamp: Long = System.currentTimeMillis()
)