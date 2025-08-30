package com.example.gestionstock.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.ChartType
import com.example.gestionstock.domain.model.DataPoint
import com.example.gestionstock.domain.repository.StockRepository
import com.example.gestionstock.domain.repository.TransactionRepository
import java.util.*

class GetDetailedAnalyticsUseCase(
    private val stockRepository: StockRepository,
    private val transactionRepository: TransactionRepository
) {
    
    fun execute(timeRange: String): Flow<List<ChartData>> {
        return combine(
            stockRepository.getAllStocks(),
            transactionRepository.getAllTransactions()
        ) { stocks, transactions ->
            
            val filteredTransactions = filterTransactionsByTimeRange(transactions, timeRange)
            
            listOf(
                // Stock Evolution Over Time
                ChartData(
                    id = "detailed_stock_evolution",
                    title = "Évolution Détaillée des Stocks",
                    type = ChartType.STOCK_EVOLUTION,
                    dataPoints = generateStockEvolutionTimeSeries(stocks, filteredTransactions),
                    xAxisLabel = "Temps",
                    yAxisLabel = "Quantité Totale",
                    color = "#4CAF50"
                ),
                
                // Shortage Trends
                ChartData(
                    id = "shortage_trends",
                    title = "Tendances des Ruptures",
                    type = ChartType.SHORTAGE_ANALYSIS,
                    dataPoints = generateShortageTrends(stocks, filteredTransactions),
                    xAxisLabel = "Période",
                    yAxisLabel = "Nombre de Ruptures",
                    color = "#F44336"
                ),
                
                // Profitability Analysis
                ChartData(
                    id = "profitability_analysis",
                    title = "Analyse de Rentabilité",
                    type = ChartType.PROFITABILITY,
                    dataPoints = generateProfitabilityAnalysis(filteredTransactions),
                    xAxisLabel = "Période",
                    yAxisLabel = "Profit (€)",
                    color = "#FF9800"
                ),
                
                // Inflow vs Outflow Trends
                ChartData(
                    id = "inflow_outflow_trends",
                    title = "Tendances Entrées/Sorties",
                    type = ChartType.INFLOW_OUTFLOW,
                    dataPoints = generateInflowOutflowTrends(filteredTransactions),
                    xAxisLabel = "Période",
                    yAxisLabel = "Quantité",
                    color = "#9C27B0"
                ),
                
                // Category Performance
                ChartData(
                    id = "category_performance",
                    title = "Performance par Catégorie",
                    type = ChartType.CATEGORY_DISTRIBUTION,
                    dataPoints = generateCategoryPerformance(stocks, filteredTransactions),
                    xAxisLabel = "Catégories",
                    yAxisLabel = "Valeur (€)",
                    color = "#00BCD4"
                )
            )
        }
    }

    private fun filterTransactionsByTimeRange(
        transactions: List<com.example.gestionstock.domain.model.Transaction>,
        timeRange: String
    ): List<com.example.gestionstock.domain.model.Transaction> {
        val calendar = Calendar.getInstance()
        val currentTime = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_YEAR, when (timeRange) {
            "7J" -> -7
            "30J" -> -30
            "90J" -> -90
            "1A" -> -365
            else -> -30
        })
        
        val startTime = calendar.timeInMillis
        
        return transactions.filter { it.dateTransaction >= startTime }
    }

    private fun generateStockEvolutionTimeSeries(
        stocks: List<com.example.gestionstock.domain.model.Stock>,
        transactions: List<com.example.gestionstock.domain.model.Transaction>
    ): List<DataPoint> {
        // Group transactions by day and calculate cumulative stock changes
        val dailyChanges = transactions
            .groupBy { getDayFromTimestamp(it.dateTransaction) }
            .mapValues { (_, dayTransactions) ->
                dayTransactions.sumOf { 
                    if (it.type == "ENTREE") it.quantite else -it.quantite 
                }
            }
            .toSortedMap()

        var cumulativeStock = stocks.sumOf { it.quantite }
        
        return dailyChanges.entries.mapIndexed { index, (day, change) ->
            cumulativeStock += change
            DataPoint(
                x = index.toFloat(),
                y = cumulativeStock.toFloat(),
                label = "Jour $day",
                timestamp = day
            )
        }
    }

    private fun generateShortageTrends(
        stocks: List<com.example.gestionstock.domain.model.Stock>,
        transactions: List<com.example.gestionstock.domain.model.Transaction>
    ): List<DataPoint> {
        // Calculate shortage count over time
        val dailyShortages = transactions
            .groupBy { getDayFromTimestamp(it.dateTransaction) }
            .mapValues { (_, dayTransactions) ->
                // Simulate shortage calculation based on transactions
                dayTransactions.count { it.type == "SORTIE" && it.quantite > 10 }
            }
            .toSortedMap()

        return dailyShortages.entries.mapIndexed { index, (day, shortageCount) ->
            DataPoint(
                x = index.toFloat(),
                y = shortageCount.toFloat(),
                label = "Jour $day",
                timestamp = day
            )
        }
    }

    private fun generateProfitabilityAnalysis(
        transactions: List<com.example.gestionstock.domain.model.Transaction>
    ): List<DataPoint> {
        val dailyProfit = transactions
            .groupBy { getDayFromTimestamp(it.dateTransaction) }
            .mapValues { (_, dayTransactions) ->
                dayTransactions.sumOf { 
                    if (it.type == "VENTE") it.quantite * it.prixUnitaire 
                    else -it.quantite * it.prixUnitaire 
                }
            }
            .toSortedMap()

        return dailyProfit.entries.mapIndexed { index, (day, profit) ->
            DataPoint(
                x = index.toFloat(),
                y = profit.toFloat(),
                label = "Jour $day",
                timestamp = day
            )
        }
    }

    private fun generateInflowOutflowTrends(
        transactions: List<com.example.gestionstock.domain.model.Transaction>
    ): List<DataPoint> {
        val dailyFlow = transactions
            .groupBy { getDayFromTimestamp(it.dateTransaction) }
            .mapValues { (_, dayTransactions) ->
                val inflow = dayTransactions.filter { it.type == "ENTREE" }.sumOf { it.quantite }
                val outflow = dayTransactions.filter { it.type == "SORTIE" }.sumOf { it.quantite }
                inflow - outflow
            }
            .toSortedMap()

        return dailyFlow.entries.mapIndexed { index, (day, netFlow) ->
            DataPoint(
                x = index.toFloat(),
                y = netFlow.toFloat(),
                label = "Jour $day",
                timestamp = day
            )
        }
    }

    private fun generateCategoryPerformance(
        stocks: List<com.example.gestionstock.domain.model.Stock>,
        transactions: List<com.example.gestionstock.domain.model.Transaction>
    ): List<DataPoint> {
        val categoryValues = stocks
            .groupBy { it.categorie }
            .mapValues { (_, categoryStocks) ->
                categoryStocks.sumOf { it.quantite * it.prix }
            }

        return categoryValues.entries.mapIndexed { index, (category, value) ->
            DataPoint(
                x = index.toFloat(),
                y = value.toFloat(),
                label = category
            )
        }
    }

    private fun getDayFromTimestamp(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}