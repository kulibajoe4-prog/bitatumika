package com.example.gestionstock.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = StockEntity::class,
            parentColumns = ["id"],
            childColumns = ["produitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val produitId: Long,
    val type: String, // "ENTREE", "SORTIE", "VENTE"
    val quantite: Int,
    val prixUnitaire: Double,
    val dateTransaction: Long = System.currentTimeMillis(),
    val description: String = ""
)