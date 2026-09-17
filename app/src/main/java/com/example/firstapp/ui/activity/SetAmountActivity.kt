package com.example.firstapp.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.databinding.ActivitySetAmountBinding
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class SetAmountActivity : AppCompatActivity() {
    private val binding by lazy { ActivitySetAmountBinding.inflate(layoutInflater) }
    private var isKhrSelected: Boolean = false
    private var accNumberKhr: String = "012976455"
    private var accNumberUsd: String = "012976455"
    private val EXCHANGE_RATE = 4100.0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        binding.tvDisplayAmount.showSoftInputOnFocus = false
        getIntentData()
        updateAccountUI()
        setupListeners()
        setupKeypad()
    }
    private fun getIntentData() {
        isKhrSelected = intent.getBooleanExtra("isKhr", false)
        accNumberKhr = intent.getStringExtra("accountKhr") ?: "012976455"
        accNumberUsd = intent.getStringExtra("accountUsd") ?: "012976455"
        val currentAmount = intent.getDoubleExtra("currentAmount", 0.0)
        if (currentAmount > 0) {
            val formatted = if (currentAmount % 1.0 == 0.0) {
                currentAmount.toLong().toString()
            } else {
                currentAmount.toString()
            }
            binding.tvDisplayAmount.setText(formatted)
            binding.tvDisplayAmount.setSelection(formatted.length)
        }
    }
    private fun updateAccountUI() {
        binding.txtCurrencyLabel.text = if (isKhrSelected) "KHR" else "USD"
        binding.txtAccountNum.text = if (isKhrSelected) accNumberKhr else accNumberUsd
        binding.btnKeyDot.isEnabled = !isKhrSelected
        binding.btnKeyDot.alpha = if (isKhrSelected) 0.3f else 1.0f
    }
    private fun setupListeners() {
        binding.backFromSetAmount.setOnClickListener {
            finish()
        }
        binding.btnAccountSelector.setOnClickListener {
            val currentText = binding.tvDisplayAmount.text.toString().trim()
            val currentAmt = currentText.toDoubleOrNull() ?: 0.0
            isKhrSelected = !isKhrSelected
            if (currentAmt > 0) {
                val convertedAmt = if (isKhrSelected) {
                    currentAmt * EXCHANGE_RATE
                } else {
                    currentAmt / EXCHANGE_RATE
                }
                val formattedText = if (isKhrSelected) {
                    convertedAmt.toLong().toString()
                } else {
                    val df = DecimalFormat("#.##", DecimalFormatSymbols(Locale.US))
                    df.format(convertedAmt)
                }
                binding.tvDisplayAmount.setText(formattedText)
                binding.tvDisplayAmount.setSelection(formattedText.length)
            }
            updateAccountUI()
        }
        binding.btnConfirmAmount.setOnClickListener {
            generateQrCode()
        }
    }
    private fun generateQrCode() {
        val amountStr = binding.tvDisplayAmount.text.toString().trim()
        val amount = amountStr.toDoubleOrNull() ?: 0.0
        val resultIntent = Intent().apply {
            putExtra("amount_val", amount)
            putExtra("isKhr", isKhrSelected)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }
    private fun setupKeypad() {
        binding.apply {
            btnKey1.setOnClickListener { handleNumberInput("1") }
            btnKey2.setOnClickListener { handleNumberInput("2") }
            btnKey3.setOnClickListener { handleNumberInput("3") }
            btnKey4.setOnClickListener { handleNumberInput("4") }
            btnKey5.setOnClickListener { handleNumberInput("5") }
            btnKey6.setOnClickListener { handleNumberInput("6") }
            btnKey7.setOnClickListener { handleNumberInput("7") }
            btnKey8.setOnClickListener { handleNumberInput("8") }
            btnKey9.setOnClickListener { handleNumberInput("9") }
            btnKey0.setOnClickListener { handleNumberInput("0") }
            btnKeyDot.setOnClickListener { handleDotInput() }
            btnKeyDelete.setOnClickListener { handleDeleteInput() }
        }
    }
    private fun handleNumberInput(number: String) {
        val currentText = binding.tvDisplayAmount.text.toString()
        if (currentText == "0") {
            binding.tvDisplayAmount.setText(number)
            binding.tvDisplayAmount.setSelection(number.length)
            return
        }
        if (currentText.contains(".")) {
            val decimalPart = currentText.substringAfter(".")
            if (decimalPart.length >= 2) {
                return
            }
        }
        if (currentText.length >= 12){
            return
        }
        val updatedText = currentText + number
        binding.tvDisplayAmount.setText(updatedText)
        binding.tvDisplayAmount.setSelection(updatedText.length)
    }
    private fun handleDotInput() {
        if (isKhrSelected) {
            return
        }
        val currentText = binding.tvDisplayAmount.text.toString()
        if (currentText.contains(".")) {
            return
        }
        val updatedText = if (currentText.isEmpty()) "0." else "$currentText."
        binding.tvDisplayAmount.setText(updatedText)
        binding.tvDisplayAmount.setSelection(updatedText.length)
    }
    private fun handleDeleteInput() {
        val currentText = binding.tvDisplayAmount.text.toString()
        if (currentText.isNotEmpty()) {
            val updatedText = currentText.dropLast(1)
            binding.tvDisplayAmount.setText(updatedText)
            binding.tvDisplayAmount.setSelection(updatedText.length)
        }
    }
}
