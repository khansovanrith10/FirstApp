package com.example.firstapp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: Int,
    val username: String,
    val fullName: String?,
    val email: String?,
    val token: String?
)
