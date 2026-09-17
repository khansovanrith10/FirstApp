package com.example.firstapp.Service

import com.example.firstapp.Api.BalanceApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ResponseInstance {
    private const val BASE_URL = "http://192.168.100.84:8081/"

    val api: BalanceApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BalanceApi::class.java)
    }
}