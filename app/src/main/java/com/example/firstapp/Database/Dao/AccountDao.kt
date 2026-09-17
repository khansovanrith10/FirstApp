package com.example.firstapp.Database.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.firstapp.Database.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<AccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity)

    @Query("SELECT * FROM accounts WHERE userId = :userId")
    suspend fun getAccountsByUserId(userId: Int): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE userId = :userId")
    fun getAccountsByUserIdFlow(userId: Int): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE accountNumber = :accountNumber LIMIT 1")
    suspend fun getAccountByNumber(accountNumber: String): AccountEntity?

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()
}
