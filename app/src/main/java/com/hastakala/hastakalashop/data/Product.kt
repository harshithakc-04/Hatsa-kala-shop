package com.hastakala.hastakalashop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val price: Double,
    val stockQuantity: Int = 0,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)