package com.example.gestionstock.domain.model

data class StockSummary(
    val totalProducts: Int,
    val shortageCount: Int,
    val totalValue: Double,
    val categoryCount: Int,
    val lastUpdated: Long = System.currentTimeMillis()
)