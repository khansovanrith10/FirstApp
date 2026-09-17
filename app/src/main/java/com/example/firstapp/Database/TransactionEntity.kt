package com.example.firstapp.Database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Int = 0,
    val accountName: String,
    val accountNumber: String,
    val amount: Double,
    val currency: String,
    val transactionType: String,
    val date: String,
    val timestamp: Long = System.currentTimeMillis()
)
