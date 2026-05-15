package com.hastakala.hastakalashop

import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.hastakala.hastakalashop.databinding.ActivityQuickBillBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class QuickBillActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQuickBillBinding
    private val vm: SaleViewModel by viewModels()

    private val items = listOf(
        "Banana Fiber Bag", "Keychain", "Wall Hanging",
        "Bamboo Basket", "Jute Tote", "Clay Pot"
    )
    private val colors = listOf(
        "Red", "Blue", "Green", "Yellow", "Natural", "Brown", "Orange", "Black"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuickBillBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.spinnerItem.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
        binding.spinnerColor.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, colors)

        binding.btnSaveSale.setOnClickListener {
            val item = binding.spinnerItem.selectedItem.toString()
            val color = binding.spinnerColor.selectedItem.toString()
            val priceText = binding.etPrice.text.toString()

            if (priceText.isEmpty()) {
                Toast.makeText(this, "Please enter a price!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceText.toDouble()
            vm.addSale(item, color, price)
            binding.tvConfirmation.text = "✅ Sale saved! $color $item for ₹${"%.2f".format(price)}"
            binding.etPrice.text?.clear()
        }
    }
}