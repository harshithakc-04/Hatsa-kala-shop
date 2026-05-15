package com.hastakala.hastakalashop.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface SalesTargetDao {

    @Insert
    suspend fun insertTarget(target: SalesTarget)

    @Update
    suspend fun updateTarget(target: SalesTarget)

    @Delete
    suspend fun deleteTarget(target: SalesTarget)

    @Query("SELECT * FROM sales_targets ORDER BY timestamp DESC")
    fun getAllTargets(): LiveData<List<SalesTarget>>

    @Query("SELECT * FROM sales_targets WHERE isCompleted = 0 ORDER BY timestamp DESC")
    fun getActiveTargets(): LiveData<List<SalesTarget>>
}