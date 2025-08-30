package com.example.gestionstock.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.gestionstock.data.dao.TransactionDao
import com.example.gestionstock.domain.model.Transaction
import com.example.gestionstock.domain.repository.TransactionRepository

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions().map { entities ->
            entities.map { entity ->
                Transaction(
                    id = entity.id,
                    produitId = entity.produitId,
                    type = entity.type,
                    quantite = entity.quantite,
                    prixUnitaire = entity.prixUnitaire,
                    dateTransaction = entity.dateTransaction,
                    description = entity.description
                )
            }
        }
    }

    override suspend fun addTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(
            com.example.gestionstock.data.entity.TransactionEntity(
                id = transaction.id,
                produitId = transaction.produitId,
                type = transaction.type,
                quantite = transaction.quantite,
                prixUnitaire = transaction.prixUnitaire,
                dateTransaction = transaction.dateTransaction,
                description = transaction.description
            )
        )
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(
            com.example.gestionstock.data.entity.TransactionEntity(
                id = transaction.id,
                produitId = transaction.produitId,
                type = transaction.type,
                quantite = transaction.quantite,
                prixUnitaire = transaction.prixUnitaire,
                dateTransaction = transaction.dateTransaction,
                description = transaction.description
            )
        )
    }

    override suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteTransaction(id)
    }

    override fun getTransactionById(id: Long): Flow<Transaction?> {
        return transactionDao.getTransactionById(id).map { entity ->
            entity?.let {
                Transaction(
                    id = it.id,
                    produitId = it.produitId,
                    type = it.type,
                    quantite = it.quantite,
                    prixUnitaire = it.prixUnitaire,
                    dateTransaction = it.dateTransaction,
                    description = it.description
                )
            }
        }
    }

    override fun getTransactionsByProductId(productId: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByProductId(productId).map { entities ->
            entities.map { entity ->
                Transaction(
                    id = entity.id,
                    produitId = entity.produitId,
                    type = entity.type,
                    quantite = entity.quantite,
                    prixUnitaire = entity.prixUnitaire,
                    dateTransaction = entity.dateTransaction,
                    description = entity.description
                )
            }
        }
    }

    override fun getTransactionsByType(type: String): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByType(type).map { entities ->
            entities.map { entity ->
                Transaction(
                    id = entity.id,
                    produitId = entity.produitId,
                    type = entity.type,
                    quantite = entity.quantite,
                    prixUnitaire = entity.prixUnitaire,
                    dateTransaction = entity.dateTransaction,
                    description = entity.description
                )
            }
        }
    }

    override fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByDateRange(startDate, endDate).map { entities ->
            entities.map { entity ->
                Transaction(
                    id = entity.id,
                    produitId = entity.produitId,
                    type = entity.type,
                    quantite = entity.quantite,
                    prixUnitaire = entity.prixUnitaire,
                    dateTransaction = entity.dateTransaction,
                    description = entity.description
                )
            }
        }
    }
}