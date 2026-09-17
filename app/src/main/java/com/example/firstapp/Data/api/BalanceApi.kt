package com.example.firstapp.data.api

import com.example.firstapp.data.model.AccountResponse
import com.example.firstapp.data.model.CreateAccount
import com.example.firstapp.data.model.LoginRequest
import com.example.firstapp.data.model.LoginResponse
import com.example.firstapp.data.model.SingleAccountResponse
import com.example.firstapp.data.model.TransactionRequest
import com.example.firstapp.data.model.TransferRequest
import com.example.firstapp.data.model.TransferResponse
import com.example.firstapp.data.model.UserAccountsWrapper
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface BalanceApi {
    @POST("api/users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    @POST("api/users/register")
    suspend fun createAccount(@Body request: CreateAccount): Response<AccountResponse>
    @GET("api/accounts/user/{userId}")
    suspend fun getUserAccounts(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String? = null
    ): Response<UserAccountsWrapper>
    @POST("api/accounts/deposit")
    suspend fun depositAccount(
        @Body request: TransactionRequest,
        @Header("Authorization") token: String? = null
    ): Response<SingleAccountResponse>
    @POST("api/accounts/transfer")
    suspend fun transferAccount(
        @Body request: TransferRequest,
        @Header("Authorization") token: String? = null
    ): Response<TransferResponse>
}
