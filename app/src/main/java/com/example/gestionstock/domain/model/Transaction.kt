package com.example.gestionstock.domain.model

data class Transaction(
    val id: Long = 0,
    val produitId: Long,
    val type: String, // "ENTREE", "SORTIE", "VENTE"
    val quantite: Int,
    val prixUnitaire: Double,
    val dateTransaction: Long = System.currentTimeMillis(),
    val description: String = ""
)