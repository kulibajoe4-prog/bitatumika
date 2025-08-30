package com.example.gestionstock.domain.model

data class ChartData(
    val id: String,
    val title: String,
    val type: ChartType,
    val dataPoints: List<DataPoint>,
    val xAxisLabel: String = "",
    val yAxisLabel: String = "",
    val color: String = "#2196F3"
)

data class DataPoint(
    val x: Float,
    val y: Float,
    val label: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

enum class ChartType(val displayName: String) {
    STOCK_EVOLUTION("Évolution Stock"),
    SHORTAGE_ANALYSIS("Analyse Ruptures"),
    PROFITABILITY("Rentabilité"),
    INFLOW_OUTFLOW("Entrées/Sorties"),
    CATEGORY_DISTRIBUTION("Répartition Catégories")
}