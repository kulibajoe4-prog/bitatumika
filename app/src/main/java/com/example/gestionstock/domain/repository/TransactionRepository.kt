package com.example.gestionstock.domain.repository

import kotlinx.coroutines.flow.Flow
import com.example.gestionstock.domain.model.Transaction

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    suspend fun addTransaction(transaction: Transaction)
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(id: Long)
    fun getTransactionById(id: Long): Flow<Transaction?>
    fun getTransactionsByProductId(productId: Long): Flow<List<Transaction>>
    fun getTransactionsByType(type: String): Flow<List<Transaction>>
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
}