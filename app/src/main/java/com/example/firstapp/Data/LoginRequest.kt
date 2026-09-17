package com.example.firstapp.Data

data class LoginRequest(
    val username: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null,
    val password: String? = null
)

data class LoginResponse(
    val success: Boolean?,
    val statusCode: Int?,
    val message: String?,
    val data: LoginData?,
    val timestamp: String?
)

data class LoginData(
    val token: String?,
    val tokenType: String?,
    val expiresIn: Long?,
    val user: LoginUser?
)

data class LoginUser(
    val userId: Int?,
    val username: String?,
    val fullName: String?,
    val phoneNumber: String?,
    val role: String?,
    val customerCif: String?
)
