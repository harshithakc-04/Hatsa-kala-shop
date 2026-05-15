package com.hastakala.hastakalashop

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.hastakala.hastakalashop.databinding.ActivityAdvancedAnalyticsBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class AdvancedAnalyticsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdvancedAnalyticsBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdvancedAnalyticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vm.allSales.observe(this) { sales ->
            if (sales.isEmpty()) {
                binding.tvNoAnalytics.visibility = android.view.View.VISIBLE
                return@observe
            }

            binding.tvNoAnalytics.visibility = android.view.View.GONE

            val totalRevenue = sales.sumOf { it.price * it.quantity }
            val totalSales = sales.size
            val avgSale = totalRevenue / totalSales

            binding.tvTotalRevenue.text = "Total Revenue: ₹${"%.2f".format(totalRevenue)}"
            binding.tvTotalSales.text = "Total Sales: $totalSales"
            binding.tvAvgSale.text = "Average Sale: ₹${"%.2f".format(avgSale)}"

            // Pie chart by item
            val itemGroups = sales.groupBy { it.itemName }
            val pieEntries = itemGroups.map { (item, itemSales) ->
                PieEntry(itemSales.size.toFloat(), item)
            }

            val pieDataSet = PieDataSet(pieEntries, "Sales by Item").apply {
                colors = ColorTemplate.MATERIAL_COLORS.toList()
                valueTextSize = 11f
                valueTextColor = Color.WHITE
            }

            binding.pieChart.apply {
                data = PieData(pieDataSet)
                description.text = "Sales Distribution"
                setEntryLabelColor(Color.BLACK)
                animateY(800)
                invalidate()
            }

            // Bar chart by color
            val colorGroups = sales.groupBy { it.color }
            val barEntries = colorGroups.entries.mapIndexed { i, (_, colorSales) ->
                BarEntry(i.toFloat(), colorSales.size.toFloat())
            }
            val colorLabels = colorGroups.keys.toList()

            val barDataSet = BarDataSet(barEntries, "Sales by Color").apply {
                colors = ColorTemplate.COLORFUL_COLORS.toList()
                valueTextSize = 10f
            }

            binding.barChart.apply {
                data = BarData(barDataSet)
                xAxis.apply {
                    valueFormatter = IndexAxisValueFormatter(colorLabels)
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                }
                description.text = "Color Popularity"
                animateY(800)
                invalidate()
            }
        }
    }
}