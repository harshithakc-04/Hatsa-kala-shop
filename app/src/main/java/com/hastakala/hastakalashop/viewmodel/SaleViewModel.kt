package com.hastakala.hastakalashop.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.hastakala.hastakalashop.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SaleViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = SaleRepository(application)
    private val db = AppDatabase.getDatabase(application)

    val allSales = repo.getAllSales()
    val bestSellers = repo.getBestSellers()
    val allProducts = db.productDao().getAllProducts()
    val allCustomers = db.customerDao().getAllCustomers()
    val allExpenses = db.expenseDao().getAllExpenses()
    val allTargets = db.salesTargetDao().getAllTargets()
    val activeTargets = db.salesTargetDao().getActiveTargets()
    val lowStockProducts = db.productDao().getLowStockProducts()

    fun getThisWeekSales(): LiveData<List<Sale>> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        return repo.getSalesFrom(cal.timeInMillis)
    }

    fun getThisMonthSales(): LiveData<List<Sale>> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        return repo.getSalesFrom(cal.timeInMillis)
    }

    fun addSale(item: String, color: String, price: Double) {
        viewModelScope.launch {
            repo.addSale(Sale(itemName = item, color = color, price = price))
        }
    }

    fun getStockCount(item: String, callback: (Int) -> Unit) {
        viewModelScope.launch {
            callback(repo.getStockCount(item))
        }
    }

    // Product
    fun addProduct(name: String, category: String, price: Double, stock: Int, desc: String) {
        viewModelScope.launch {
            db.productDao().insertProduct(
                Product(name = name, category = category,
                    price = price, stockQuantity = stock, description = desc)
            )
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch { db.productDao().deleteProduct(product) }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch { db.productDao().updateProduct(product) }
    }

    // Customer
    fun addCustomer(name: String, phone: String, address: String) {
        viewModelScope.launch {
            db.customerDao().insertCustomer(
                Customer(name = name, phone = phone, address = address)
            )
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch { db.customerDao().deleteCustomer(customer) }
    }

    // Expense
    fun addExpense(title: String, amount: Double, category: String, notes: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            db.expenseDao().insertExpense(
                Expense(title = title, amount = amount,
                    category = category, date = date, notes = notes)
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { db.expenseDao().deleteExpense(expense) }
    }

    // Sales Target
    fun addTarget(amount: Double, period: String, startDate: String, endDate: String) {
        viewModelScope.launch {
            db.salesTargetDao().insertTarget(
                SalesTarget(targetAmount = amount, period = period,
                    startDate = startDate, endDate = endDate)
            )
        }
    }

    fun completeTarget(target: SalesTarget) {
        viewModelScope.launch {
            db.salesTargetDao().updateTarget(target.copy(isCompleted = true))
        }
    }

    fun deleteTarget(target: SalesTarget) {
        viewModelScope.launch { db.salesTargetDao().deleteTarget(target) }
    }
}