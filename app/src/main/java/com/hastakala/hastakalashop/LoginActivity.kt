package com.hastakala.hastakalashop

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hastakala.hastakalashop.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences("HastaKala", MODE_PRIVATE)

        binding.btnLogin.setOnClickListener {
            val shopName = binding.etShopName.text.toString()
            val pin = binding.etPin.text.toString()

            if (shopName.isEmpty() || pin.isEmpty()) {
                Toast.makeText(this,
                    "Please enter shop name and PIN!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val savedName = prefs.getString("shop_name", "") ?: ""
            val savedPin = prefs.getString("shop_pin", "") ?: ""

            if (savedName.isEmpty()) {
                Toast.makeText(this,
                    "No account found! Please register first.",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (shopName == savedName && pin == savedPin) {
                prefs.edit().putBoolean("is_logged_in", true).apply()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this,
                    "Wrong shop name or PIN!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRegister.setOnClickListener {
            val shopName = binding.etShopName.text.toString()
            val pin = binding.etPin.text.toString()

            if (shopName.isEmpty() || pin.isEmpty()) {
                Toast.makeText(this,
                    "Please enter shop name and PIN!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pin.length < 4) {
                Toast.makeText(this,
                    "PIN must be at least 4 digits!",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit()
                .putString("shop_name", shopName)
                .putString("shop_pin", pin)
                .putBoolean("is_logged_in", true)
                .apply()

            Toast.makeText(this,
                "✅ Shop registered! Welcome $shopName",
                Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}