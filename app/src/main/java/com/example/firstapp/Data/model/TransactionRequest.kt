package com.example.firstapp.data.model

data class TransactionRequest(
    val accountName: String = "Transfer",
    val accountNumber: String,
    val amount: Double,
    val currency: String,
    val date: String
)
data class TransferRequest(
    val senderAccountNumber: String,
    val receiverAccountNumber: String,
    val amount: Double
)
