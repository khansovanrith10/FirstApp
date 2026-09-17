package com.example.firstapp.Data

data class AccountResponse(
    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val data: List<AccountData>?,
    val timestamp: String?
)

data class SingleAccountResponse(
    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val data: AccountData?,
    val timestamp: String?
)

data class AccountData(
    val id: Int? = null,
    val accountNumber: String,
    val accountName: String = "User",
    val currency: String,
    val balance: Double
)




