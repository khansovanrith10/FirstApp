package com.example.firstapp.View.ViewPgae

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.Service.ResponseInstance
import com.example.firstapp.View.SignInActivity
import com.example.firstapp.databinding.ActivityBanlaceBinding
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class BanlaceActivity : AppCompatActivity() {
    private val binding by lazy { ActivityBanlaceBinding.inflate(layoutInflater) }
    private var eyeClose = false
    companion object {
        private var currentlyKHR: Double = 0.0
        private var currentlyUSD: Double = 0.0
    }
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        sharedPreferences = getSharedPreferences("Transfer", MODE_PRIVATE)
        binding.cardCard.setOnClickListener {
            startActivity(Intent(this, CardActivity::class.java))
        }
        binding.transferMoney.setOnClickListener {
            startActivity(Intent(this, TransferMoneyActivity::class.java))
        }
        binding.routeToProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        loadBalances()
        setupPieChart()
        FetchBalanceFromApi()
        binding.cardDeposit.setOnClickListener {
            startActivity(Intent(this, ScreenDepositActivity::class.java))
        }
        val openQrListener = {
            startActivity(Intent(this, OwnQrCodeActivity::class.java))
        }
        binding.ownQrCode.setOnClickListener { openQrListener() }
        binding.cardOwnQr.setOnClickListener { openQrListener() }
        binding.cardScanQr.setOnClickListener {
            startActivity(Intent(this, ScannerActivity::class.java))
        }
        evenEyeCheck()
        binding.btnNotifi.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
            finish()
        }
        User()
    }

    override fun onResume() {
        super.onResume()
        loadBalances()
        User()
        gotTransferMoney()
        updateBalanceDisplay()
        FetchBalanceFromApi()
    }
    private fun User() {
        val accountName = sharedPreferences.getString("account_name", null)
        if (!accountName.isNullOrEmpty()) {
            binding.txtUsername.text = "សួស្ដី $accountName"
        } else {
            val signInPref = getSharedPreferences("SingIN", MODE_PRIVATE)
            val userEmail = signInPref.getString("useremail", "")
            if (!userEmail.isNullOrEmpty()) {
                binding.txtUsername.text = "សួស្ដី $userEmail"
            } else {
                binding.txtUsername.text = "សួស្ដី"
            }
        }
    }

    private fun loadBalances() {
        currentlyKHR = sharedPreferences.getFloat("balance_khr", 0.00f).toDouble()
        currentlyUSD = sharedPreferences.getFloat("balance_usd", 0.00f).toDouble()
    }

    private fun saveBalances() {
        sharedPreferences.edit()
            .putFloat("balance_khr", currentlyKHR.toFloat())
            .putFloat("balance_usd", currentlyUSD.toFloat())
            .apply()
    }

    private fun gotTransferMoney() {
        val amountStr = sharedPreferences.getString("pending_amount", null)
            ?: sharedPreferences.getString("amount", null)
        val currency = sharedPreferences.getString("pending_currency", null)
            ?: sharedPreferences.getString("currency", "KHR") ?: "KHR"

        if (!amountStr.isNullOrEmpty()) {
            val transferAmount = amountStr.toDoubleOrNull() ?: 0.00
            if (transferAmount > 0) {
                if (currency == "KHR") {
                    currentlyKHR = (currentlyKHR - transferAmount).coerceAtLeast(0.0)
                } else {
                    currentlyUSD = (currentlyUSD - transferAmount).coerceAtLeast(0.0)
                }

                saveBalances()

                sharedPreferences.edit()
                    .remove("pending_amount")
                    .remove("pending_currency")
                    .remove("amount")
                    .remove("currency")
                    .remove("account")
                    .apply()
            }
        }
    }
    private fun FetchBalanceFromApi() {
        lifecycleScope.launch {
            try {
                val signInPref = getSharedPreferences("SingIN", MODE_PRIVATE)
                val loggedUserId = signInPref.getInt("userId", 15)
                val userFilterName = signInPref.getString("username", "Vanrith") ?: "Vanrith"
                val rawToken = signInPref.getString("token", null)
                val authHeader = if (!rawToken.isNullOrEmpty()) "Bearer $rawToken" else null

                Log.d("RetrofitRequest", "Fetching accounts for userId $loggedUserId...")
                val responseApi = ResponseInstance.api.getUserAccounts(loggedUserId, authHeader)
                if (responseApi.isSuccessful && responseApi.body()?.user != null) {
                    val userDetail = responseApi.body()?.user
                    val name = userDetail?.fullName ?: userDetail?.username ?: userFilterName
                    val accounts = userDetail?.accounts ?: emptyList()

                    val apiKhr = accounts.filter { it.currency.equals("KHR", ignoreCase = true) }.sumOf { it.balance }
                    val apiUsd = accounts.filter { it.currency.equals("USD", ignoreCase = true) }.sumOf { it.balance }

                    val localKhr = sharedPreferences.getFloat("balance_khr", -1f).toDouble()
                    val localUsd = sharedPreferences.getFloat("balance_usd", -1f).toDouble()

                    currentlyKHR = if (localKhr in 0.0..<apiKhr) localKhr else apiKhr
                    currentlyUSD = if (localUsd in 0.0..<apiUsd) localUsd else apiUsd

                    val khrAcc = accounts.firstOrNull { it.currency.equals("KHR", ignoreCase = true) }?.accountNumber
                        ?: "ACC-KHR-$loggedUserId"
                    val usdAcc = accounts.firstOrNull { it.currency.equals("USD", ignoreCase = true) }?.accountNumber
                        ?: "ACC-USD-$loggedUserId"

                    saveBalances()

                    sharedPreferences.edit()
                        .putString("account_name", name)
                        .putString("account_khr", khrAcc)
                        .putString("account_usd", usdAcc)
                        .apply()
                    User()

                    updateBalanceDisplay()
                    Log.d("RetrofitSuccess", "Loaded user $loggedUserId accounts: Name=$name, KHR=$currentlyKHR, USD=$currentlyUSD")
                } else {
                    val responseAll = ResponseInstance.api.getAccounts(authHeader)
                    if (responseAll.isSuccessful && responseAll.body()?.data != null) {
                        val allAccounts = responseAll.body()?.data ?: emptyList()

                        val matchedAccounts = allAccounts.filter {
                            it.accountName.contains(userFilterName, ignoreCase = true) ||
                            it.accountNumber.contains(userFilterName, ignoreCase = true)
                        }

                        val accountsToUse = if (matchedAccounts.isNotEmpty()) matchedAccounts else allAccounts
                        val name = accountsToUse.firstOrNull()?.accountName
                            ?.replace(" (USD)", "")
                            ?.replace(" (KHR)", "") ?: userFilterName

                        val apiKhr = accountsToUse.filter { it.currency.equals("KHR", ignoreCase = true) }.sumOf { it.balance }
                        val apiUsd = accountsToUse.filter { it.currency.equals("USD", ignoreCase = true) }.sumOf { it.balance }

                        val khrAcc = accountsToUse.firstOrNull { it.currency.equals("KHR", ignoreCase = true) }?.accountNumber
                            ?: "ACC-KHR-$loggedUserId"
                        val usdAcc = accountsToUse.firstOrNull { it.currency.equals("USD", ignoreCase = true) }?.accountNumber
                            ?: "ACC-USD-$loggedUserId"

                        val localKhr = sharedPreferences.getFloat("balance_khr", -1f).toDouble()
                        val localUsd = sharedPreferences.getFloat("balance_usd", -1f).toDouble()

                        currentlyKHR = if (localKhr in 0.0..<apiKhr) localKhr else apiKhr
                        currentlyUSD = if (localUsd in 0.0..<apiUsd) localUsd else apiUsd

                        saveBalances()

                        sharedPreferences.edit()
                            .putString("account_name", name)
                            .putString("account_khr", khrAcc)
                            .putString("account_usd", usdAcc)
                            .apply()
                        User()

                        updateBalanceDisplay()
                        Log.d("RetrofitSuccess", "Loaded accounts: Name=$name, KHR=$currentlyKHR, USD=$currentlyUSD")
                    } else {
                        Log.e("RetrofitError", "Response not successful: ${responseAll.code()}")
                    }
                }
            } catch (e: Exception) {
                Log.e("RetrofitException", "Failed to connect: ${e.message}", e)
            }
        }
    }

    private fun updateBalanceDisplay() {
        val formatter = DecimalFormat("#,##0.00")
        if (!eyeClose) {
            binding.moneyKhr.text = formatter.format(currentlyKHR)
            binding.moneyUsd.text = formatter.format(currentlyUSD)
        } else {
            binding.moneyKhr.text = "•••"
            binding.moneyUsd.text = "•••"
        }
        setupPieChart()
    }

    private fun evenEyeCheck() {
        binding.eyeCheck.setOnClickListener {
            eyeClose = !eyeClose
            updateBalanceDisplay()
        }
    }

    private fun setupPieChart() {
        val pieChart = binding.donutChart

        val khrVal = if (currentlyKHR > 0 || currentlyUSD > 0) currentlyKHR.toFloat() else 50f
        val usdVal = if (currentlyKHR > 0 || currentlyUSD > 0) (currentlyUSD * 4000.0).toFloat() else 50f

        val entries = listOf(
            PieEntry(if (khrVal > 0f || usdVal > 0f) khrVal else 50f),
            PieEntry(if (khrVal > 0f || usdVal > 0f) usdVal else 50f)
        )

        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                Color.parseColor("#27AE60"), // Green for KHR
                Color.parseColor("#F39C12")  // Orange for USD
            )
            setDrawValues(false)
            sliceSpace = 4f
        }

        pieChart.apply {
            data = PieData(dataSet)
            isDrawHoleEnabled = true
            holeRadius = 75f
            setHoleColor(Color.TRANSPARENT)
            setDrawEntryLabels(false)
            legend.isEnabled = false
            description.isEnabled = false
            centerText = "2 Accounts"
            setCenterTextColor(Color.WHITE)
            setCenterTextSize(10f)
            setTouchEnabled(false)
            animateY(500)
            invalidate()
        }
    }
}