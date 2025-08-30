package com.example.gestionstock.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.ChartType
import com.example.gestionstock.domain.model.DataPoint
import com.example.gestionstock.domain.repository.StockRepository
import com.example.gestionstock.domain.repository.TransactionRepository

class GetChartDataUseCase(
    private val stockRepository: StockRepository,
    private val transactionRepository: TransactionRepository
) {
    
    fun execute(chartType: ChartType): Flow<List<ChartData>> {
        return when (chartType) {
            ChartType.STOCK_EVOLUTION -> getStockEvolutionData()
            ChartType.SHORTAGE_ANALYSIS -> getShortageAnalysisData()
            ChartType.PROFITABILITY -> getProfitabilityData()
            ChartType.INFLOW_OUTFLOW -> getInflowOutflowData()
            ChartType.CATEGORY_DISTRIBUTION -> getCategoryDistributionData()
        }
    }

    private fun getStockEvolutionData(): Flow<List<ChartData>> {
        return stockRepository.getAllStocks().map { stocks ->
            listOf(
                ChartData(
                    id = "stock_evolution",
                    title = "Évolution des Stocks",
                    type = ChartType.STOCK_EVOLUTION,
                    dataPoints = stocks.mapIndexed { index, stock ->
                        DataPoint(
                            x = index.toFloat(),
                            y = stock.quantite.toFloat(),
                            label = stock.nom
                        )
                    },
                    xAxisLabel = "Produits",
                    yAxisLabel = "Quantité",
                    color = "#4CAF50"
                )
            )
        }
    }

    private fun getShortageAnalysisData(): Flow<List<ChartData>> {
        return stockRepository.getAllStocks().map { stocks ->
            val shortageData = stocks.filter { it.quantite < it.seuilMin }
            listOf(
                ChartData(
                    id = "shortage_analysis",
                    title = "Analyse des Ruptures",
                    type = ChartType.SHORTAGE_ANALYSIS,
                    dataPoints = shortageData.mapIndexed { index, stock ->
                        DataPoint(
                            x = index.toFloat(),
                            y = (it.seuilMin - it.quantite).toFloat(),
                            label = stock.nom
                        )
                    },
                    xAxisLabel = "Produits en Rupture",
                    yAxisLabel = "Déficit",
                    color = "#F44336"
                )
            )
        }
    }

    private fun getProfitabilityData(): Flow<List<ChartData>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            val profitByProduct = transactions
                .groupBy { it.produitId }
                .mapValues { (_, trans) ->
                    trans.sumOf { 
                        if (it.type == "VENTE") it.quantite * it.prixUnitaire 
                        else -it.quantite * it.prixUnitaire 
                    }
                }
            
            listOf(
                ChartData(
                    id = "profitability",
                    title = "Rentabilité par Produit",
                    type = ChartType.PROFITABILITY,
                    dataPoints = profitByProduct.entries.mapIndexed { index, (produitId, profit) ->
                        DataPoint(
                            x = index.toFloat(),
                            y = profit.toFloat(),
                            label = "Produit $produitId"
                        )
                    },
                    xAxisLabel = "Produits",
                    yAxisLabel = "Profit (€)",
                    color = "#FF9800"
                )
            )
        }
    }

    private fun getInflowOutflowData(): Flow<List<ChartData>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            val inflowOutflow = transactions
                .groupBy { it.type }
                .mapValues { (_, trans) -> trans.sumOf { it.quantite } }
            
            listOf(
                ChartData(
                    id = "inflow_outflow",
                    title = "Entrées vs Sorties",
                    type = ChartType.INFLOW_OUTFLOW,
                    dataPoints = listOf(
                        DataPoint(
                            x = 0f,
                            y = inflowOutflow["ENTREE"]?.toFloat() ?: 0f,
                            label = "Entrées"
                        ),
                        DataPoint(
                            x = 1f,
                            y = inflowOutflow["SORTIE"]?.toFloat() ?: 0f,
                            label = "Sorties"
                        )
                    ),
                    xAxisLabel = "Type",
                    yAxisLabel = "Quantité",
                    color = "#9C27B0"
                )
            )
        }
    }

    private fun getCategoryDistributionData(): Flow<List<ChartData>> {
        return stockRepository.getAllStocks().map { stocks ->
            val categoryDistribution = stocks
                .groupBy { it.categorie }
                .mapValues { (_, stocksInCategory) -> stocksInCategory.size }
            
            listOf(
                ChartData(
                    id = "category_distribution",
                    title = "Répartition par Catégorie",
                    type = ChartType.CATEGORY_DISTRIBUTION,
                    dataPoints = categoryDistribution.entries.mapIndexed { index, (category, count) ->
                        DataPoint(
                            x = index.toFloat(),
                            y = count.toFloat(),
                            label = category
                        )
                    },
                    xAxisLabel = "Catégories",
                    yAxisLabel = "Nombre de Produits",
                    color = "#00BCD4"
                )
            )
        }
    }
}