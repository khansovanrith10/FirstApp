package com.example.firstapp.data.model

data class UserAccountsWrapper(
    val status: String,
    val message: String,
    val user: UserDetail?
)
data class UserAccountsResponse(
    val status: String,
    val message: String,
    val accounts: List<AccountData>?
)
data class UserDetail(
    val userId: Int,
    val username: String,
    val fullName: String,
    val useremail: String,
    val accounts: List<AccountData>?
)
