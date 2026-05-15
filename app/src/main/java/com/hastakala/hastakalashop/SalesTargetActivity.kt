package com.hastakala.hastakalashop

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hastakala.hastakalashop.data.SalesTarget
import com.hastakala.hastakalashop.databinding.ActivitySalesTargetBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

class SalesTargetActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySalesTargetBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySalesTargetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvTargets.layoutManager = LinearLayoutManager(this)

        vm.allSales.observe(this) { sales ->
            val totalSales = sales.sumOf { it.price * it.quantity }
            binding.tvCurrentSales.text = "Current Sales: ₹${"%.2f".format(totalSales)}"
        }

        vm.allTargets.observe(this) { targets ->
            if (targets.isEmpty()) {
                binding.tvNoTargets.visibility = View.VISIBLE
                binding.rvTargets.visibility = View.GONE
            } else {
                binding.tvNoTargets.visibility = View.GONE
                binding.rvTargets.visibility = View.VISIBLE
                binding.rvTargets.adapter = TargetAdapter(
                    targets,
                    onComplete = { target ->
                        vm.completeTarget(target)
                        Toast.makeText(this,
                            "Target marked complete!", Toast.LENGTH_SHORT).show()
                    },
                    onDelete = { target ->
                        vm.deleteTarget(target)
                        Toast.makeText(this,
                            "Target deleted!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        binding.btnAddTarget.setOnClickListener {
            val amountStr = binding.etTargetAmount.text.toString()
            val period = binding.etTargetPeriod.text.toString()
            val startDate = binding.etStartDate.text.toString()
            val endDate = binding.etEndDate.text.toString()

            if (amountStr.isEmpty() || period.isEmpty()) {
                Toast.makeText(this,
                    "Please fill amount and period!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            vm.addTarget(
                amountStr.toDouble(), period,
                startDate.ifEmpty { fmt.format(Date()) },
                endDate.ifEmpty { fmt.format(Date()) }
            )

            binding.etTargetAmount.text?.clear()
            binding.etTargetPeriod.text?.clear()
            binding.etStartDate.text?.clear()
            binding.etEndDate.text?.clear()

            Toast.makeText(this, "✅ Target set!", Toast.LENGTH_SHORT).show()
        }
    }

    class TargetAdapter(
        private val targets: List<SalesTarget>,
        private val onComplete: (SalesTarget) -> Unit,
        private val onDelete: (SalesTarget) -> Unit
    ) : RecyclerView.Adapter<TargetAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tvPeriod: TextView = view.findViewById(R.id.tvTargetPeriod)
            val tvAmount: TextView = view.findViewById(R.id.tvTargetAmount)
            val tvDates: TextView = view.findViewById(R.id.tvTargetDates)
            val tvStatus: TextView = view.findViewById(R.id.tvTargetStatus)
            val tvComplete: TextView = view.findViewById(R.id.tvCompleteTarget)
            val tvDelete: TextView = view.findViewById(R.id.tvDeleteTarget)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context)
                .inflate(R.layout.item_sales_target, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val t = targets[position]
            holder.tvPeriod.text = t.period
            holder.tvAmount.text = "Target: ₹${"%.2f".format(t.targetAmount)}"
            holder.tvDates.text = "${t.startDate} to ${t.endDate}"
            holder.tvStatus.text = if (t.isCompleted) "✅ Achieved!" else "⏳ In Progress"
            holder.tvStatus.setTextColor(
                if (t.isCompleted)
                    android.graphics.Color.parseColor("#2E7D32")
                else
                    android.graphics.Color.parseColor("#E65100")
            )
            holder.tvComplete.setOnClickListener { onComplete(t) }
            holder.tvDelete.setOnClickListener { onDelete(t) }
        }

        override fun getItemCount() = targets.size
    }
}