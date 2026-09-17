package com.example.firstapp.Data

data class TransferResponse(
    val success: Boolean?,
    val statusCode: Long?,
    val message: String?,
    val data: TransferData?,
    val timestamp: String?
)

data class TransferData(
    val transactionId: String?,
    val dateTime: String?,
    val fromAccount: String?,
    val toAccount: String?,
    val fromCurrency: String?,
    val toCurrency: String?,
    val amount: Double?,
    val amountType: String?,
    val debit: Double?,
    val credit: Double?,
    val exchangeRate: Double?,
    val rateType: String?,
    val rateDescription: String?,
    val fromAccountBalance: Double?,
    val toAccountBalance: Double?
)