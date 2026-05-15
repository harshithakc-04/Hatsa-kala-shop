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
import com.hastakala.hastakalashop.data.Product
import com.hastakala.hastakalashop.databinding.ActivityInventoryBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class InventoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityInventoryBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvInventory.layoutManager = LinearLayoutManager(this)

        vm.allProducts.observe(this) { products ->
            if (products.isEmpty()) {
                binding.tvNoInventory.visibility = View.VISIBLE
                binding.rvInventory.visibility = View.GONE
                binding.tvInventorySummary.text = "No products added yet!"
            } else {
                binding.tvNoInventory.visibility = View.GONE
                binding.rvInventory.visibility = View.VISIBLE

                val lowStock = products.count { it.stockQuantity <= 3 }
                val totalItems = products.sumOf { it.stockQuantity }
                binding.tvInventorySummary.text =
                    "Total Items: $totalItems • Low Stock: $lowStock products"

                binding.rvInventory.adapter = InventoryAdapter(products)
            }
        }
    }

    class InventoryAdapter(private val products: List<Product>) :
        RecyclerView.Adapter<InventoryAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tvProductName)
            val tvCategory: TextView = view.findViewById(R.id.tvProductCategory)
            val tvPrice: TextView = view.findViewById(R.id.tvProductPrice)
            val tvStock: TextView = view.findViewById(R.id.tvProductStock)
            val tvDelete: TextView = view.findViewById(R.id.tvDeleteProduct)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context)
                .inflate(R.layout.item_product, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val p = products[position]
            holder.tvName.text = p.name
            holder.tvCategory.text = p.category
            holder.tvPrice.text = "₹${"%.2f".format(p.price)}"
            holder.tvStock.text = if (p.stockQuantity <= 3)
                "⚠️ Low Stock: ${p.stockQuantity}" else "Stock: ${p.stockQuantity}"
            holder.tvStock.setTextColor(
                if (p.stockQuantity <= 3)
                    android.graphics.Color.parseColor("#B71C1C")
                else android.graphics.Color.parseColor("#2E7D32")
            )
            holder.tvDelete.visibility = View.GONE
        }

        override fun getItemCount() = products.size
    }
}