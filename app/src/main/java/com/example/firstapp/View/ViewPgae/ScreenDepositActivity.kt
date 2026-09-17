package com.example.firstapp.View.ViewPgae

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.Data.TransactionRequest
import com.example.firstapp.Data.TransferRequest
import com.example.firstapp.R
import com.example.firstapp.Service.ResponseInstance
import com.example.firstapp.databinding.ActivityScreenDepositBinding
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScreenDepositActivity : AppCompatActivity() {
    private val binding by lazy { ActivityScreenDepositBinding.inflate(layoutInflater) }
    private var isKhr = true
    private val moneyKhr = "KHR"
    private val moneyUsd = "USD"
    private lateinit var sharePref: SharedPreferences
    private var isScannerInstalled = false
    private lateinit var scanner: GmsBarcodeScanner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        sharePref = getSharedPreferences("Transfer", MODE_PRIVATE)

        binding.backFromDeposit.setOnClickListener {
            finish()
        }

        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
        scanner = GmsBarcodeScanning.getClient(this, options)
        installGoogleScanner()

        binding.btnScanner.setOnClickListener {
            startActivity(Intent(this, ScannerActivity::class.java))
        }

        val scannedAccount = intent.getStringExtra("scanned_qr_account")
        if (!scannedAccount.isNullOrEmpty()) {
            binding.txtNumber.setText(scannedAccount)
        }

        savingCheck()
        setupTransfer()
    }

    private fun installGoogleScanner() {
        val moduleInstall = ModuleInstall.getClient(this)
        val moduleInstallRequest = ModuleInstallRequest.newBuilder()
            .addApi(GmsBarcodeScanning.getClient(this))
            .build()

        moduleInstall.installModules(moduleInstallRequest)
            .addOnSuccessListener {
                isScannerInstalled = true
            }
            .addOnFailureListener {
                isScannerInstalled = false
            }
    }

    private fun updateBalanceDisplay() {
        val khrBal = sharePref.getFloat("balance_khr", 0.00f).toDouble()
        val usdBal = sharePref.getFloat("balance_usd", 0.00f).toDouble()
        val formatter = DecimalFormat("#,##0.00")
        val currentBal = if (isKhr) khrBal else usdBal
        val currencyStr = if (isKhr) moneyKhr else moneyUsd
        binding.txtExchangeMoney.setText("Saving Money : ${formatter.format(currentBal)} $currencyStr")
    }

    private fun savingCheck() {
        updateBalanceDisplay()
        val toggleCurrency = {
            isKhr = !isKhr
            updateBalanceDisplay()
        }
        binding.txtChange.setOnClickListener { toggleCurrency() }
        binding.txtExchangeMoney.setOnClickListener { toggleCurrency() }
    }

    private fun setupTransfer() {
        binding.btnAgree.setOnClickListener {
            val accNumber = binding.txtNumber.text.toString().trim()
            val amountMoney = binding.txtAmount.text.toString().trim()
            val amountValue = amountMoney.toDoubleOrNull()

            if (accNumber.isEmpty()) {
                Toast.makeText(this, "សូមបញ្ចូលលេខគណនី", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (amountValue == null || amountValue <= 0) {
                Toast.makeText(this, "សូមបញ្ចូលចំនួនទឹកប្រាក់ត្រឹមត្រូវ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val khrBal = sharePref.getFloat("balance_khr", 0.00f).toDouble()
            val usdBal = sharePref.getFloat("balance_usd", 0.00f).toDouble()
            val availableBalance = if (isKhr) khrBal else usdBal
            val currency = if (isKhr) moneyKhr else moneyUsd
            val formatter = DecimalFormat("#,##0.00")

            // Validate that the transfer amount does not exceed the available balance
            if (amountValue > availableBalance) {
                Toast.makeText(
                    this,
                    "ទឹកប្រាក់មិនគ្រប់គ្រាន់! សមតុល្យដែលមានគឺ ${formatter.format(availableBalance)} $currency",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            // Deduct amount from current balance
            val newBalance = availableBalance - amountValue
            if (isKhr) {
                sharePref.edit().putFloat("balance_khr", newBalance.toFloat()).apply()
            } else {
                sharePref.edit().putFloat("balance_usd", newBalance.toFloat()).apply()
            }

            val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            lifecycleScope.launch {
                try {
                    val signInPref = getSharedPreferences("SingIN", MODE_PRIVATE)
                    val rawToken = signInPref.getString("token", null)
                    val authHeader = if (!rawToken.isNullOrEmpty()) "Bearer $rawToken" else null

                    val sourceAccount = if (currency == "KHR") "ACC-KHR-1947" else "ACC-USD-2520"
                    val transferReq = TransferRequest(
                        fromAccount = sourceAccount,
                        toAccount = accNumber,
                        amount = amountValue,
                        currency = currency,
                        fromCurrency = currency,
                        toCurrency = currency
                    )
                    val response = ResponseInstance.api.transferAccount(transferReq, authHeader)
                    if (response.isSuccessful) {
                        Log.d("TRANSFER_SUCCESS", "Successfully transferred on Spring Boot: ${response.body()}")
                        val updatedBal = response.body()?.data?.fromAccountBalance
                        if (updatedBal != null) {
                            if (currency == "KHR") {
                                sharePref.edit().putFloat("balance_khr", updatedBal.toFloat()).apply()
                            } else {
                                sharePref.edit().putFloat("balance_usd", updatedBal.toFloat()).apply()
                            }
                        }
                    } else {
                        val request = TransactionRequest(
                            accountNumber = accNumber,
                            accountName = "Transfer",
                            currency = currency,
                            balance = amountValue
                        )
                        ResponseInstance.api.postAccount(request, authHeader)
                        Log.e("TRANSFER_ERROR", "Transfer failed code: ${response.code()}, attempted deposit fallback")
                    }
                } catch (e: Exception) {
                    Log.e("TRANSFER_EXCEPTION", "Exception during transfer: ${e.message}", e)
                }
            }

            val existingJson = sharePref.getString("transaction_list", "[]") ?: "[]"
            val jsonArray = try {
                JSONArray(existingJson)
            } catch (_: Exception) {
                JSONArray()
            }

            val newTransaction = JSONObject().apply {
                put("image_item", R.drawable.card_)
                put("acc_number", accNumber)
                put("data_time", dateStr)
                put("money_store", amountValue)
                put("key_money", currency)
            }
            jsonArray.put(newTransaction)

            sharePref.edit().apply {
                putString("account", accNumber)
                putString("amount", amountMoney)
                putString("currency", currency)
                putString("transaction_list", jsonArray.toString())
                apply()
            }

            Toast.makeText(this, "ផ្ទេរប្រាក់បានជោគជ័យ $amountMoney $currency", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
