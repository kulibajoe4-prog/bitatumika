package com.example.gestionstock.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.gestionstock.domain.usecase.GetStockSummaryUseCase
import com.example.gestionstock.domain.usecase.GetChartDataUseCase
import com.example.gestionstock.domain.model.StockSummary
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.ChartType

class AccueilViewModel(
    private val getStockSummaryUseCase: GetStockSummaryUseCase,
    private val getChartDataUseCase: GetChartDataUseCase
) : ViewModel() {

    private val _stockSummary = MutableStateFlow(
        StockSummary(
            totalProducts = 0,
            shortageCount = 0,
            totalValue = 0.0,
            categoryCount = 0
        )
    )
    val stockSummary: StateFlow<StockSummary> = _stockSummary.asStateFlow()

    private val _chartPreview = MutableStateFlow<ChartData?>(null)
    val chartPreview: StateFlow<ChartData?> = _chartPreview.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        // Auto-refresh every 30 seconds for real-time updates
        viewModelScope.launch {
            while (true) {
                loadDashboardData()
                kotlinx.coroutines.delay(30000)
            }
        }
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load stock summary
                getStockSummaryUseCase.execute()
                    .collect { summary ->
                        _stockSummary.value = summary
                    }

                // Load chart preview (stock evolution)
                getChartDataUseCase.execute(ChartType.STOCK_EVOLUTION)
                    .collect { chartDataList ->
                        _chartPreview.value = chartDataList.firstOrNull()
                    }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshData() {
        loadDashboardData()
    }
}