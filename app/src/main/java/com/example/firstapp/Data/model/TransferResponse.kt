package com.example.firstapp.data.model

data class TransferResponse(
    val status: String,
    val message: String,
    val data: TransferData?
)
data class TransferData(
    val senderAccountNumber: String,
    val receiverAccountNumber: String,
    val amount: Double,
    val newSenderBalance: Double,
    val newReceiverBalance: Double
)
