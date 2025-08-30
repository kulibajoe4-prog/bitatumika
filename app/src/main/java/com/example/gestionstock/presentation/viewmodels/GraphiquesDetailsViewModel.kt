package com.example.gestionstock.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.gestionstock.domain.usecase.GetChartDataUseCase
import com.example.gestionstock.domain.usecase.GetDetailedAnalyticsUseCase
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.ChartType

class GraphiquesDetailsViewModel(
    private val getChartDataUseCase: GetChartDataUseCase,
    private val getDetailedAnalyticsUseCase: GetDetailedAnalyticsUseCase
) : ViewModel() {

    private val _chartDataList = MutableStateFlow<List<ChartData>>(emptyList())
    val chartDataList: StateFlow<List<ChartData>> = _chartDataList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedTimeRange = MutableStateFlow("30J")
    val selectedTimeRange: StateFlow<String> = _selectedTimeRange.asStateFlow()

    private val _isGridView = MutableStateFlow(true)
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    init {
        // Real-time updates every 30 seconds
        viewModelScope.launch {
            while (true) {
                loadDetailedCharts()
                kotlinx.coroutines.delay(30000)
            }
        }
    }

    fun loadDetailedCharts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                getDetailedAnalyticsUseCase.execute(_selectedTimeRange.value)
                    .collect { chartData ->
                        _chartDataList.value = chartData
                    }
            } catch (e: Exception) {
                // Handle error
                _chartDataList.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectTimeRange(range: String) {
        _selectedTimeRange.value = range
        loadDetailedCharts()
    }

    fun toggleViewMode() {
        _isGridView.value = !_isGridView.value
    }

    fun refreshData() {
        loadDetailedCharts()
    }
}