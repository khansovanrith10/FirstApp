package com.example.firstapp.Data

data class UserAccountsWrapper(
    val success: Boolean?,
    val statusCode: Int?,
    val message: String?,
    val data: UserAccountsResponse?
)

data class UserAccountsResponse(
    val id: Int?,
    val customerCif: String?,
    val branchCode: String?,
    val status: String?,
    val openedAt: String?,
    val user: UserDetail?
)

data class UserDetail(
    val id: Int?,
    val username: String?,
    val fullName: String?,
    val phoneNumber: String?,
    val status: String?,
    val createdAt: String?,
    val accounts: List<AccountData>?
)
