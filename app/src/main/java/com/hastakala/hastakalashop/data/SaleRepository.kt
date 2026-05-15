package com.hastakala.hastakalashop.data

import android.content.Context

class SaleRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val dao = db.saleDao()

    suspend fun addSale(sale: Sale) = dao.insertSale(sale)
    fun getAllSales() = dao.getAllSales()
    fun getSalesFrom(start: Long) = dao.getSalesFrom(start)
    fun getBestSellers() = dao.getBestSellers()
    suspend fun getStockCount(item: String) = dao.getStockCount(item)
}