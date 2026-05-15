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
import com.hastakala.hastakalashop.data.Product
import com.hastakala.hastakalashop.databinding.ActivityProductManagementBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class ProductManagementActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductManagementBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvProducts.layoutManager = LinearLayoutManager(this)

        vm.allProducts.observe(this) { products ->
            if (products.isEmpty()) {
                binding.tvNoProducts.visibility = View.VISIBLE
                binding.rvProducts.visibility = View.GONE
            } else {
                binding.tvNoProducts.visibility = View.GONE
                binding.rvProducts.visibility = View.VISIBLE
                binding.rvProducts.adapter = ProductAdapter(products) { product ->
                    vm.deleteProduct(product)
                    Toast.makeText(this, "Product deleted!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnAddProduct.setOnClickListener {
            val name = binding.etProductName.text.toString()
            val category = binding.etProductCategory.text.toString()
            val priceStr = binding.etProductPrice.text.toString()
            val stockStr = binding.etProductStock.text.toString()
            val desc = binding.etProductDesc.text.toString()

            if (name.isEmpty() || category.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this,
                    "Please fill name, category and price!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            vm.addProduct(
                name, category, priceStr.toDouble(),
                stockStr.toIntOrNull() ?: 0, desc
            )

            binding.etProductName.text?.clear()
            binding.etProductCategory.text?.clear()
            binding.etProductPrice.text?.clear()
            binding.etProductStock.text?.clear()
            binding.etProductDesc.text?.clear()

            Toast.makeText(this, "✅ Product added!", Toast.LENGTH_SHORT).show()
        }
    }

    class ProductAdapter(
        private val products: List<Product>,
        private val onDelete: (Product) -> Unit
    ) : RecyclerView.Adapter<ProductAdapter.VH>() {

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
            holder.tvStock.text = "Stock: ${p.stockQuantity}"
            holder.tvStock.setTextColor(
                if (p.stockQuantity <= 3)
                    android.graphics.Color.parseColor("#B71C1C")
                else
                    android.graphics.Color.parseColor("#2E7D32")
            )
            holder.tvDelete.setOnClickListener { onDelete(p) }
        }

        override fun getItemCount() = products.size
    }
}