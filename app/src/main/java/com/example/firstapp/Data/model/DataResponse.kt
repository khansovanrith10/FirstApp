package com.example.firstapp.data.model

data class AccountResponse(
    val status: String,
    val message: String,
    val user: AccountData?
)
data class SingleAccountResponse(
    val status: String,
    val message: String,
    val account: AccountData?
)
data class AccountData(
    val accountId: Int,
    val accountNumber: String,
    val accountType: String,
    val balance: Double,
    val currency: String
)
