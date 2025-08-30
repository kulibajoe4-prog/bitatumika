package com.example.gestionstock.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestionstock.presentation.viewmodels.AccueilViewModel
import com.example.gestionstock.presentation.components.DynamicChart
import com.example.gestionstock.domain.model.ChartType
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccueilScreen(
    onNavigateToGraphiques: () -> Unit = {},
    onNavigateToStock: () -> Unit = {},
    viewModel: AccueilViewModel = koinViewModel()
) {
    val stockSummary by viewModel.stockSummary.collectAsState()
    val chartPreview by viewModel.chartPreview.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Text(
                text = "Tableau de Bord",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            // Summary Cards
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(getSummaryCards(stockSummary)) { card ->
                    SummaryCard(
                        title = card.title,
                        value = card.value,
                        icon = card.icon,
                        color = card.color,
                        onClick = card.onClick
                    )
                }
            }
        }

        item {
            // Chart Preview Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Aperçu Graphiques",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = onNavigateToGraphiques) {
                            Text("Voir Plus")
                        }
                    }

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        chartPreview?.let { chart ->
                            DynamicChart(
                                chartData = chart,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            // Quick Actions
            Text(
                text = "Actions Rapides",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToStock,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Gérer Stock")
                }
                
                OutlinedButton(
                    onClick = onNavigateToGraphiques,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Voir Graphiques")
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(160.dp)
            .height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            
            Column {
                Text(
                    text = value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private data class SummaryCardData(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit = {}
)

private fun getSummaryCards(
    stockSummary: com.example.gestionstock.domain.model.StockSummary
): List<SummaryCardData> {
    return listOf(
        SummaryCardData(
            title = "Total Produits",
            value = stockSummary.totalProducts.toString(),
            icon = Icons.Default.Inventory,
            color = Color(0xFF4CAF50)
        ),
        SummaryCardData(
            title = "Ruptures",
            value = stockSummary.shortageCount.toString(),
            icon = Icons.Default.Warning,
            color = Color(0xFFF44336)
        ),
        SummaryCardData(
            title = "Valeur Stock",
            value = "${stockSummary.totalValue}€",
            icon = Icons.Default.TrendingUp,
            color = Color(0xFF2196F3)
        ),
        SummaryCardData(
            title = "Catégories",
            value = stockSummary.categoryCount.toString(),
            icon = Icons.Default.Analytics,
            color = Color(0xFF9C27B0)
        )
    )
}