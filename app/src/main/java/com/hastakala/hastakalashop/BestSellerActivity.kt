package com.hastakala.hastakalashop

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import com.hastakala.hastakalashop.databinding.ActivityBestSellerBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class BestSellerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBestSellerBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBestSellerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vm.bestSellers.observe(this) { results ->
            if (results.isEmpty()) return@observe

            val entries = results.take(6).map { r ->
                PieEntry(r.totalQty.toFloat(), "${r.itemName} (${r.color})")
            }

            val dataSet = PieDataSet(entries, "Best Sellers").apply {
                colors = ColorTemplate.MATERIAL_COLORS.toList()
                valueTextSize = 12f
                valueTextColor = Color.WHITE
            }

            binding.pieChart.apply {
                data = PieData(dataSet)
                description.text = "Sales by item & color"
                setEntryLabelColor(Color.BLACK)
                setEntryLabelTextSize(11f)
                animateY(800)
                invalidate()
            }
        }
    }
}