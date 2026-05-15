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
import com.hastakala.hastakalashop.data.Customer
import com.hastakala.hastakalashop.databinding.ActivityCustomerTrackingBinding
import com.hastakala.hastakalashop.viewmodel.SaleViewModel

class CustomerTrackingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCustomerTrackingBinding
    private val vm: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvCustomers.layoutManager = LinearLayoutManager(this)

        vm.allCustomers.observe(this) { customers ->
            if (customers.isEmpty()) {
                binding.tvNoCustomers.visibility = View.VISIBLE
                binding.rvCustomers.visibility = View.GONE
                binding.tvCustomerCount.text = "Total Customers: 0"
            } else {
                binding.tvNoCustomers.visibility = View.GONE
                binding.rvCustomers.visibility = View.VISIBLE
                binding.tvCustomerCount.text = "Total Customers: ${customers.size}"
                binding.rvCustomers.adapter = CustomerAdapter(customers) { customer ->
                    vm.deleteCustomer(customer)
                    Toast.makeText(this, "Customer deleted!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnAddCustomer.setOnClickListener {
            val name = binding.etCustomerName.text.toString()
            val phone = binding.etCustomerPhone.text.toString()
            val address = binding.etCustomerAddress.text.toString()

            if (name.isEmpty()) {
                Toast.makeText(this,
                    "Please enter customer name!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            vm.addCustomer(name, phone, address)

            binding.etCustomerName.text?.clear()
            binding.etCustomerPhone.text?.clear()
            binding.etCustomerAddress.text?.clear()

            Toast.makeText(this, "✅ Customer added!", Toast.LENGTH_SHORT).show()
        }
    }

    class CustomerAdapter(
        private val customers: List<Customer>,
        private val onDelete: (Customer) -> Unit
    ) : RecyclerView.Adapter<CustomerAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tvCustomerName)
            val tvPhone: TextView = view.findViewById(R.id.tvCustomerPhone)
            val tvAddress: TextView = view.findViewById(R.id.tvCustomerAddress)
            val tvDelete: TextView = view.findViewById(R.id.tvDeleteCustomer)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context)
                .inflate(R.layout.item_customer, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val c = customers[position]
            holder.tvName.text = c.name
            holder.tvPhone.text = "Phone: ${c.phone.ifEmpty { "Not provided" }}"
            holder.tvAddress.text = "Address: ${c.address.ifEmpty { "Not provided" }}"
            holder.tvDelete.setOnClickListener { onDelete(c) }
        }

        override fun getItemCount() = customers.size
    }
}