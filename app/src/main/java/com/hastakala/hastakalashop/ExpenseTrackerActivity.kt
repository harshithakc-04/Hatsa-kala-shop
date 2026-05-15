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
import com.hastakala.hastakalashop.data.Expense
import com.hastakala.hastakalashop.databinding.ActivityExpenseTrackerBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

class ExpenseTrackerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityExpenseTrackerBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpenseTrackerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvExpenses.layoutManager = LinearLayoutManager(this)

        vm.allExpenses.observe(this) { expenses ->
            if (expenses.isEmpty()) {
                binding.tvNoExpenses.visibility = View.VISIBLE
                binding.rvExpenses.visibility = View.GONE
                binding.tvTotalExpenses.text = "Total Expenses: ₹0.00"
            } else {
                binding.tvNoExpenses.visibility = View.GONE
                binding.rvExpenses.visibility = View.VISIBLE
                val total = expenses.sumOf { it.amount }
                binding.tvTotalExpenses.text = "Total Expenses: ₹${"%.2f".format(total)}"
                binding.rvExpenses.adapter = ExpenseAdapter(expenses) { expense ->
                    vm.deleteExpense(expense)
                    Toast.makeText(this, "Expense deleted!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        vm.allSales.observe(this) { sales ->
            val totalSales = sales.sumOf { it.price * it.quantity }
            binding.tvTotalSales.text = "Total Sales: ₹${"%.2f".format(totalSales)}"
        }

        binding.btnAddExpense.setOnClickListener {
            val title = binding.etExpenseTitle.text.toString()
            val amountStr = binding.etExpenseAmount.text.toString()
            val category = binding.etExpenseCategory.text.toString()
            val notes = binding.etExpenseNotes.text.toString()

            if (title.isEmpty() || amountStr.isEmpty() || category.isEmpty()) {
                Toast.makeText(this,
                    "Please fill title, amount and category!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            vm.addExpense(title, amountStr.toDouble(), category, notes)

            binding.etExpenseTitle.text?.clear()
            binding.etExpenseAmount.text?.clear()
            binding.etExpenseCategory.text?.clear()
            binding.etExpenseNotes.text?.clear()

            Toast.makeText(this, "✅ Expense saved!", Toast.LENGTH_SHORT).show()
        }
    }

    class ExpenseAdapter(
        private val expenses: List<Expense>,
        private val onDelete: (Expense) -> Unit
    ) : RecyclerView.Adapter<ExpenseAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitle: TextView = view.findViewById(R.id.tvExpenseTitle)
            val tvAmount: TextView = view.findViewById(R.id.tvExpenseAmount)
            val tvCategory: TextView = view.findViewById(R.id.tvExpenseCategory)
            val tvDate: TextView = view.findViewById(R.id.tvExpenseDate)
            val tvDelete: TextView = view.findViewById(R.id.tvDeleteExpense)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context)
                .inflate(R.layout.item_expense, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val e = expenses[position]
            holder.tvTitle.text = e.title
            holder.tvAmount.text = "₹${"%.2f".format(e.amount)}"
            holder.tvCategory.text = e.category
            holder.tvDate.text = e.date
            holder.tvDelete.setOnClickListener { onDelete(e) }
        }

        override fun getItemCount() = expenses.size
    }
}