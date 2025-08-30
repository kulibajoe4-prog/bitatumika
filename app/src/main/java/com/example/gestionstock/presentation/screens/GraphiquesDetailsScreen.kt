package com.example.gestionstock.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestionstock.presentation.viewmodels.GraphiquesDetailsViewModel
import com.example.gestionstock.presentation.components.DynamicChart
import com.example.gestionstock.presentation.components.InteractiveChart
import com.example.gestionstock.domain.model.ChartType
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphiquesDetailsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: GraphiquesDetailsViewModel = koinViewModel()
) {
    val chartDataList by viewModel.chartDataList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedTimeRange by viewModel.selectedTimeRange.collectAsState()
    val isGridView by viewModel.isGridView.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadDetailedCharts()
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("Analyses Détaillées") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Retour"
                    )
                }
            },
            actions = {
                IconButton(onClick = { viewModel.refreshData() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualiser"
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Time Range Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("7J", "30J", "90J", "1A").forEach { range ->
                    FilterChip(
                        onClick = { viewModel.selectTimeRange(range) },
                        label = { Text(range) },
                        selected = selectedTimeRange == range
                    )
                }
            }

            // View Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = { viewModel.toggleViewMode() },
                    label = { Text(if (isGridView) "Vue Liste" else "Vue Grille") },
                    selected = false
                )
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                if (isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(chartDataList) { chartData ->
                            InteractiveChart(
                                chartData = chartData,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                onChartClick = { /* Handle chart interaction */ }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(chartDataList) { chartData ->
                            InteractiveChart(
                                chartData = chartData,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp),
                                onChartClick = { /* Handle chart interaction */ }
                            )
                        }
                    }
                }
            }
        }
    }
}