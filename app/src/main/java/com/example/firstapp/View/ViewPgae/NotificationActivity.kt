package com.example.firstapp.View.ViewPgae

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.firstapp.Adapter.TransactionAdapter
import com.example.firstapp.Data.TransactionData
import com.example.firstapp.R
import com.example.firstapp.Service.ResponseInstance
import com.example.firstapp.databinding.ActivityNotificationBinding
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationActivity : AppCompatActivity() {
    private val binding by lazy { ActivityNotificationBinding.inflate(layoutInflater) }
    private lateinit var sharPref: SharedPreferences
    private val transactionList = mutableListOf<TransactionData>()
    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        sharPref = getSharedPreferences("Transfer", MODE_PRIVATE)
        adapter = TransactionAdapter(transactionList)
        binding.apply {
            btnBack.setOnClickListener {
                startActivity(Intent(this@NotificationActivity, BanlaceActivity::class.java))
                finish()
            }
            recycleItem.adapter = adapter
            recycleItem.layoutManager = LinearLayoutManager(this@NotificationActivity)
        }
        updateNotificationList(emptyList())
        fetchNotificationsFromApi()
    }

    private fun updateNotificationList(apiItems: List<TransactionData>) {
        val localTransfers = loadTransactions()
        val defaultItems = if (localTransfers.isEmpty() && apiItems.isEmpty()) {
            getDefaultNotifications()
        } else {
            emptyList()
        }

        val combinedList = (localTransfers + apiItems + defaultItems)
            .distinctBy { "${it.acc_number}_${it.money_store}_${it.key_money}" }
            .sortedByDescending { it.money_store }

        transactionList.clear()
        transactionList.addAll(combinedList)
        adapter.notifyDataSetChanged()
    }

    private fun fetchNotificationsFromApi() {
        lifecycleScope.launch {
            try {
                val signInPref = getSharedPreferences("SingIN", MODE_PRIVATE)
                val loggedUserId = signInPref.getInt("userId", 15)
                val rawToken = signInPref.getString("token", null)
                val authHeader = if (!rawToken.isNullOrEmpty()) "Bearer $rawToken" else null

                val apiItems = mutableListOf<TransactionData>()

                // Fetch user specific accounts first
                val responseUser = ResponseInstance.api.getUserAccounts(loggedUserId, authHeader)
                if (responseUser.isSuccessful && responseUser.body()?.user?.accounts != null) {
                    val accounts = responseUser.body()?.user?.accounts ?: emptyList()
                    val dateNow = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

                    accounts.forEach { acc ->
                        apiItems.add(
                            TransactionData(
                                image_item = R.drawable.card_,
                                acc_number = "Deposit to ${acc.accountNumber}",
                                data_time = dateNow,
                                money_store = acc.balance,
                                key_money = acc.currency
                            )
                        )
                    }
                }

                // Fetch overall system accounts
                val responseAll = ResponseInstance.api.getAccounts(authHeader)
                if (responseAll.isSuccessful && responseAll.body()?.data != null) {
                    val allAccounts = responseAll.body()?.data ?: emptyList()
                    val timestamp = responseAll.body()?.timestamp ?: SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                    allAccounts.forEach { acc ->
                        apiItems.add(
                            TransactionData(
                                image_item = R.drawable.card_,
                                acc_number = "Transfer to ${acc.accountName} (${acc.accountNumber})",
                                data_time = timestamp,
                                money_store = acc.balance,
                                key_money = acc.currency
                            )
                        )
                    }
                }

                updateNotificationList(apiItems)
                Log.d("NotificationActivity", "Loaded ${transactionList.size} notifications successfully")
            } catch (e: Exception) {
                Log.e("NotificationActivity", "Error loading notifications API: ${e.message}", e)
                updateNotificationList(emptyList())
            }
        }
    }

    private fun loadTransactions(): List<TransactionData> {
        val transactionsJson = sharPref.getString("transaction_list", "[]") ?: "[]"
        val listItems = mutableListOf<TransactionData>()

        try {
            val jsonArray = JSONArray(transactionsJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val item = TransactionData(
                    image_item = obj.optInt("image_item", R.drawable.card_),
                    acc_number = obj.optString("acc_number", ""),
                    data_time = obj.optString("data_time", ""),
                    money_store = obj.optDouble("money_store", 0.00),
                    key_money = obj.optString("key_money", "KHR")
                )
                listItems.add(item)
            }
        } catch (e: Exception) {
            Log.e("NotificationActivity", "Error parsing local transactions JSON", e)
        }
        return listItems
    }

    private fun getDefaultNotifications(): List<TransactionData> {
        val dateNow = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        return listOf(
            TransactionData(
                image_item = R.drawable.card_,
                acc_number = "Transfer to ACC-KHR-8499",
                data_time = dateNow,
                money_store = 500000.00,
                key_money = "KHR"
            ),
            TransactionData(
                image_item = R.drawable.card_,
                acc_number = "Deposit to ACC-USD-3640",
                data_time = dateNow,
                money_store = 150.00,
                key_money = "USD"
            ),
            TransactionData(
                image_item = R.drawable.card_,
                acc_number = "Welcome Account Bonus",
                data_time = dateNow,
                money_store = 10000.00,
                key_money = "KHR"
            )
        )
    }
}