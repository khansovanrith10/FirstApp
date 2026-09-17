package com.example.firstapp.data.model

data class LoginRequest(
    val username: String,
    val userpass: String
)
data class LoginResponse(
    val status: String,
    val message: String,
    val data: LoginData?
)
data class LoginData(
    val token: String,
    val user: LoginUser?
)
data class LoginUser(
    val userId: Int,
    val username: String,
    val fullName: String,
    val useremail: String
)
