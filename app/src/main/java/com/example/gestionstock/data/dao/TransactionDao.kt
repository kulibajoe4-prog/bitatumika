package com.example.gestionstock.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.gestionstock.data.entity.TransactionEntity

@Dao
interface TransactionDao {
    
    @Query("SELECT * FROM transactions ORDER BY dateTransaction DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE id = :id")
    fun getTransactionById(id: Long): Flow<TransactionEntity?>
    
    @Query("SELECT * FROM transactions WHERE produitId = :productId ORDER BY dateTransaction DESC")
    fun getTransactionsByProductId(productId: Long): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY dateTransaction DESC")
    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE dateTransaction BETWEEN :startDate AND :endDate ORDER BY dateTransaction DESC")
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
    
    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)
    
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)
    
    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()
}