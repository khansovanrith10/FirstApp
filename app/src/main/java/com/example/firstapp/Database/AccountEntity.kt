package com.example.firstapp.Database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Int,
    val accountNumber: String,
    val accountName: String,
    val currency: String,
    val balance: Double
)
