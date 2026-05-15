package com.hastakala.hastakalashop.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface SaleDao {

    @Insert
    suspend fun insertSale(sale: Sale)

    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): LiveData<List<Sale>>

    @Query("SELECT * FROM sales WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    fun getSalesFrom(startTime: Long): LiveData<List<Sale>>

    @Query("SELECT itemName, color, SUM(quantity) as totalQty FROM sales GROUP BY itemName, color ORDER BY totalQty DESC")
    fun getBestSellers(): LiveData<List<BestSellerResult>>

    @Query("SELECT COUNT(*) FROM sales WHERE itemName = :item")
    suspend fun getStockCount(item: String): Int
}

data class BestSellerResult(
    val itemName: String,
    val color: String,
    val totalQty: Int
)