package com.hastakala.hastakalashop

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hastakala.hastakalashop.databinding.ActivityStockAlertBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class StockAlertActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStockAlertBinding
    private val vm: SaleViewModel by viewModels()

    private val allItems = listOf(
        "Banana Fiber Bag", "Keychain", "Wall Hanging",
        "Bamboo Basket", "Jute Tote", "Clay Pot"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockAlertBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvStockAlerts.layoutManager = LinearLayoutManager(this)

        val alerts = mutableListOf<String>()
        var checked = 0
        for (item in allItems) {
            vm.getStockCount(item) { count ->
                if (count < 3) {
                    alerts.add("⚠️ $item — Only $count sold recently. Make more!")
                } else {
                    alerts.add("✅ $item — $count sold. Good stock.")
                }
                checked++
                if (checked == allItems.size) {
                    runOnUiThread {
                        binding.rvStockAlerts.adapter = AlertAdapter(alerts)
                    }
                }
            }
        }
    }

    class AlertAdapter(private val items: List<String>) :
        RecyclerView.Adapter<AlertAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tv: TextView = view.findViewById(android.R.id.text1)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false)
            view.setPadding(16, 16, 16, 16)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            holder.tv.text = items[position]
            holder.tv.textSize = 14f
        }

        override fun getItemCount() = items.size
    }
}