package com.hastakala.hastakalashop

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.hastakala.hastakalashop.databinding.ActivityMainBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("HastaKala", MODE_PRIVATE)
        val shopName = prefs.getString("shop_name", "Hasta-Kala Shop") ?: "Hasta-Kala Shop"
        binding.tvShopName.text = shopName

        vm.allSales.observe(this) { sales ->
            val today = System.currentTimeMillis() - 86_400_000
            val todaySales = sales.filter { it.timestamp >= today }
            val total = todaySales.sumOf { it.price * it.quantity }
            binding.tvTodaySummary.text =
                "Today: ${todaySales.size} sales • ₹${"%.2f".format(total)} earned"
        }

        binding.btnQuickBill.setOnClickListener {
            startActivity(Intent(this, QuickBillActivity::class.java))
        }
        binding.btnBestSeller.setOnClickListener {
            startActivity(Intent(this, BestSellerActivity::class.java))
        }
        binding.btnStockAlert.setOnClickListener {
            startActivity(Intent(this, StockAlertActivity::class.java))
        }
        binding.btnIncomeLog.setOnClickListener {
            startActivity(Intent(this, IncomeLogActivity::class.java))
        }
        binding.btnProductManagement.setOnClickListener {
            startActivity(Intent(this, ProductManagementActivity::class.java))
        }
        binding.btnCustomerTracking.setOnClickListener {
            startActivity(Intent(this, CustomerTrackingActivity::class.java))
        }
        binding.btnInventory.setOnClickListener {
            startActivity(Intent(this, InventoryActivity::class.java))
        }
        binding.btnBillGeneration.setOnClickListener {
            startActivity(Intent(this, BillGenerationActivity::class.java))
        }
        binding.btnExpenseTracker.setOnClickListener {
            startActivity(Intent(this, ExpenseTrackerActivity::class.java))
        }
        binding.btnSalesTarget.setOnClickListener {
            startActivity(Intent(this, SalesTargetActivity::class.java))
        }
        binding.btnAdvancedAnalytics.setOnClickListener {
            startActivity(Intent(this, AdvancedAnalyticsActivity::class.java))
        }
        binding.btnLogout.setOnClickListener {
            prefs.edit().putBoolean("is_logged_in", false).apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}