package com.example.gestionstock.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.gestionstock.domain.usecase.GetChartDataUseCase
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.ChartType

class StatiqueViewModel(
    private val getChartDataUseCase: GetChartDataUseCase
) : ViewModel() {

    private val _chartDataList = MutableStateFlow<List<ChartData>>(emptyList())
    val chartDataList: StateFlow<List<ChartData>> = _chartDataList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedMetrics = MutableStateFlow(
        setOf(ChartType.STOCK_EVOLUTION, ChartType.SHORTAGE_ANALYSIS)
    )
    val selectedMetrics: StateFlow<Set<ChartType>> = _selectedMetrics.asStateFlow()

    init {
        // Auto-refresh every 45 seconds for real-time updates
        viewModelScope.launch {
            while (true) {
                loadStatistics()
                kotlinx.coroutines.delay(45000)
            }
        }
    }

    fun loadStatistics() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val allChartData = mutableListOf<ChartData>()
                
                _selectedMetrics.value.forEach { chartType ->
                    getChartDataUseCase.execute(chartType)
                        .collect { chartData ->
                            allChartData.addAll(chartData)
                        }
                }
                
                _chartDataList.value = allChartData
            } catch (e: Exception) {
                // Handle error
                _chartDataList.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleMetric(chartType: ChartType) {
        val currentMetrics = _selectedMetrics.value.toMutableSet()
        if (currentMetrics.contains(chartType)) {
            currentMetrics.remove(chartType)
        } else {
            currentMetrics.add(chartType)
        }
        _selectedMetrics.value = currentMetrics
        loadStatistics()
    }

    fun refreshData() {
        loadStatistics()
    }
}