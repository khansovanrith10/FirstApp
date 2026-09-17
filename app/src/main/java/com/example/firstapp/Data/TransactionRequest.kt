package com.example.firstapp.Data

data class TransactionRequest(
    val accountNumber: String,
    val accountName: String = "Transfer",
    val currency: String,
    val balance: Double,
    val amount: Double = balance
)

data class TransferRequest(
    val fromAccount: String,
    val toAccount: String,
    val amount: Double,
    val currency: String = "KHR",
    val fromCurrency: String = currency,
    val toCurrency: String = currency
)
