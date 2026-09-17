package com.example.firstapp.data.repository

import android.content.Context
import com.example.firstapp.data.db.AccountEntity
import com.example.firstapp.data.db.AppDatabase
import com.example.firstapp.data.db.TransactionEntity
import com.example.firstapp.data.db.UserEntity
import kotlinx.coroutines.flow.Flow

class DatabaseRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    val userDao = db.userDao()
    val accountDao = db.accountDao()
    val transactionDao = db.transactionDao()
    suspend fun saveUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun getUserById(userId: Int) = userDao.getUserById(userId)
    suspend fun getCurrentUser() = userDao.getCurrentUser()
    suspend fun clearUsers() = userDao.clearUsers()
    suspend fun saveAccount(account: AccountEntity) = accountDao.insertAccount(account)
    suspend fun saveAccounts(accounts: List<AccountEntity>) = accountDao.insertAccounts(accounts)
    suspend fun getAccounts(userId: Int) = accountDao.getAccountsByUserId(userId)
    fun getAccountsFlow(userId: Int): Flow<List<AccountEntity>> = accountDao.getAccountsByUserIdFlow(userId)
    suspend fun updateAccount(account: AccountEntity) = accountDao.updateAccount(account)
    suspend fun addTransaction(transaction: TransactionEntity) = transactionDao.insertTransaction(transaction)
    suspend fun addTransactions(transactions: List<TransactionEntity>) = transactionDao.insertTransactions(transactions)
    suspend fun getAllTransactions() = transactionDao.getAllTransactions()
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactionsFlow()
    suspend fun getTransactionsByUserId(userId: Int) = transactionDao.getTransactionsByUserId(userId)
}
