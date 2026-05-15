package com.hastakala.hastakalashop

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hastakala.hastakalashop.data.Sale
import com.hastakala.hastakalashop.databinding.ActivityIncomeLogBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

class IncomeLogActivity : AppCompatActivity() {
    private lateinit var binding: ActivityIncomeLogBinding
    private val vm: SaleViewModel by viewModels()
    private var currentObserver: androidx.lifecycle.Observer<List<Sale>>? = null
    private var currentLiveData: LiveData<List<Sale>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIncomeLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvIncomeLog.layoutManager = LinearLayoutManager(this)

        binding.rgFilter.setOnCheckedChangeListener { _, checkedId ->
            val liveData = if (checkedId == R.id.rbWeek) vm.getThisWeekSales()
            else vm.getThisMonthSales()
            observe(liveData)
        }

        observe(vm.getThisWeekSales())
    }

    private fun observe(liveData: LiveData<List<Sale>>) {
        currentLiveData?.let { ld -> currentObserver?.let { ld.removeObserver(it) } }
        val observer = androidx.lifecycle.Observer<List<Sale>> { sales ->
            val total = sales.sumOf { it.price * it.quantity }
            binding.tvTotalIncome.text = "Total: ₹${"%.2f".format(total)}"
            binding.rvIncomeLog.adapter = SaleAdapter(sales)
        }
        currentObserver = observer
        currentLiveData = liveData
        liveData.observe(this, observer)
    }

    class SaleAdapter(private val sales: List<Sale>) :
        RecyclerView.Adapter<SaleAdapter.VH>() {

        private val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tvItem: TextView = view.findViewById(R.id.tvItemName)
            val tvColor: TextView = view.findViewById(R.id.tvColor)
            val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_sale, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val s = sales[position]
            holder.tvItem.text = s.itemName
            holder.tvColor.text = "${s.color} • ${fmt.format(Date(s.timestamp))}"
            holder.tvPrice.text = "₹${"%.2f".format(s.price)}"
        }

        override fun getItemCount() = sales.size
    }
}