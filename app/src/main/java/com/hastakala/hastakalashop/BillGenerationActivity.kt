package com.hastakala.hastakalashop

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.hastakala.hastakalashop.databinding.ActivityBillGenerationBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

class BillGenerationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBillGenerationBinding
    private val vm: SaleViewModel by viewModels()
    private var billText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBillGenerationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("HastaKala", MODE_PRIVATE)
        val shopName = prefs.getString("shop_name", "Hasta-Kala Shop") ?: "Hasta-Kala Shop"

        val items = listOf(
            "Banana Fiber Bag", "Keychain", "Wall Hanging",
            "Bamboo Basket", "Jute Tote", "Clay Pot"
        )
        val colors = listOf(
            "Red", "Blue", "Green", "Yellow", "Natural", "Brown", "Orange", "Black"
        )

        binding.spinnerBillItem.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
        binding.spinnerBillColor.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, colors)

        binding.btnGenerateBill.setOnClickListener {
            val item = binding.spinnerBillItem.selectedItem.toString()
            val color = binding.spinnerBillColor.selectedItem.toString()
            val priceStr = binding.etBillPrice.text.toString()
            val qty = binding.etBillQty.text.toString().toIntOrNull() ?: 1
            val customerName = binding.etBillCustomer.text.toString()

            if (priceStr.isEmpty()) {
                Toast.makeText(this, "Please enter price!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toDouble()
            val total = price * qty
            val date = SimpleDateFormat("dd/MM/yyyy hh:mm a",
                Locale.getDefault()).format(Date())

            billText = """
================================
        $shopName
================================
Date: $date
--------------------------------
Customer: ${customerName.ifEmpty { "Walk-in Customer" }}
--------------------------------
Item: $color $item
Quantity: $qty
Price: ₹${"%.2f".format(price)} each
--------------------------------
TOTAL: ₹${"%.2f".format(total)}
================================
Thank you for your purchase!
================================
            """.trimIndent()

            binding.tvBillPreview.text = billText

            // Save sale
            vm.addSale(item, color, price)

            Toast.makeText(this, "✅ Bill generated!", Toast.LENGTH_SHORT).show()
        }

        binding.btnShareBill.setOnClickListener {
            if (billText.isEmpty()) {
                Toast.makeText(this,
                    "Please generate a bill first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, billText)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Bill via"))
        }
    }
}