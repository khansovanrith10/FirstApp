package com.example.firstapp.ui.activity

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.firstapp.data.model.TransactionData
import com.example.firstapp.databinding.ActivityNotificationBinding
import com.example.firstapp.ui.adapter.TransactionAdapter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationActivity : AppCompatActivity() {
    private val binding by lazy { ActivityNotificationBinding.inflate(layoutInflater) }
    private lateinit var adapter: TransactionAdapter
    private lateinit var sharPref: SharedPreferences
    private val gson = Gson()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        sharPref = getSharedPreferences("Transfer", MODE_PRIVATE)
        binding.btnBack.setOnClickListener {
            startActivity(Intent(this@NotificationActivity, BalanceActivity::class.java))
            finish()
        }
        binding.recycleItem.layoutManager = LinearLayoutManager(this)
        loadAndDisplayTransactions()
    }
    override fun onResume() {
        super.onResume()
        loadAndDisplayTransactions()
    }
    private fun loadAndDisplayTransactions() {
        val localTransfers = loadTransactions()
        val defaultItems = if (localTransfers.isEmpty()) {
            listOf(
                TransactionData(
                    accountName = "Transfer to ACC-KHR-8499",
                    accountNumber = "ACC-KHR-8499",
                    date = SimpleDateFormat("dd MMM, yyyy", Locale.US).format(Date()),
                    amount = "- 10,000.00 ៛"
                )
            )
        } else {
            emptyList()
        }
        val combinedList = ArrayList(localTransfers + defaultItems)
        adapter = TransactionAdapter(combinedList)
        binding.recycleItem.adapter = adapter
    }
    private fun loadTransactions(): List<TransactionData> {
        val json = sharPref.getString("transactions_list", null) ?: return emptyList()
        val type = object : TypeToken<List<TransactionData>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
