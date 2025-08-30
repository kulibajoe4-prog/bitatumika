package com.example.gestionstock.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.gestionstock.domain.model.StockSummary
import com.example.gestionstock.domain.repository.StockRepository

class GetStockSummaryUseCase(
    private val stockRepository: StockRepository
) {
    
    fun execute(): Flow<StockSummary> {
        return stockRepository.getAllStocks().map { stocks ->
            val totalProducts = stocks.size
            val shortageCount = stocks.count { it.quantite < it.seuilMin }
            val totalValue = stocks.sumOf { it.quantite * it.prix }
            val categoryCount = stocks.map { it.categorie }.distinct().size

            StockSummary(
                totalProducts = totalProducts,
                shortageCount = shortageCount,
                totalValue = totalValue,
                categoryCount = categoryCount
            )
        }
    }
}