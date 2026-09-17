package com.example.firstapp.Api

import com.example.firstapp.Data.AccountResponse
import com.example.firstapp.Data.CreatAccount
import com.example.firstapp.Data.LoginRequest
import com.example.firstapp.Data.LoginResponse
import com.example.firstapp.Data.SingleAccountResponse
import com.example.firstapp.Data.TransactionRequest
import com.example.firstapp.Data.TransferRequest
import com.example.firstapp.Data.TransferResponse
import com.example.firstapp.Data.UserAccountsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface BalanceApi {
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/bank-accounts/open")
    suspend fun createAccount(
        @Body request: CreatAccount,
        @Header("Authorization") token: String? = null
    ): Response<SingleAccountResponse>

    @GET("api/accounts/all")
    suspend fun getAccounts(
        @Header("Authorization") token: String? = null
    ): Response<AccountResponse>

    @GET("api/users/{userId}/accounts")
    suspend fun getUserAccounts(
        @Path("userId") userId: Int = 12,
        @Header("Authorization") token: String? = null
    ): Response<UserAccountsResponse>

    @POST("api/accounts/deposit")
    suspend fun postAccount(
        @Body request: TransactionRequest,
        @Header("Authorization") token: String? = null
    ): Response<SingleAccountResponse>

    @POST("api/accounts/transfer")
    suspend fun transferAccount(
        @Body request: TransferRequest,
        @Header("Authorization") token: String? = null
    ): Response<TransferResponse>
}