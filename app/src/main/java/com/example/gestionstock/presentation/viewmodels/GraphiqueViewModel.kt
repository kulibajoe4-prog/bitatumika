package com.example.gestionstock.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.gestionstock.domain.usecase.GetChartDataUseCase
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.ChartType

class GraphiqueViewModel(
    private val getChartDataUseCase: GetChartDataUseCase
) : ViewModel() {

    private val _chartDataList = MutableStateFlow<List<ChartData>>(emptyList())
    val chartDataList: StateFlow<List<ChartData>> = _chartDataList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedChartType = MutableStateFlow(ChartType.STOCK_EVOLUTION)
    val selectedChartType: StateFlow<ChartType> = _selectedChartType.asStateFlow()

    init {
        // Auto-refresh every 30 seconds for real-time updates
        viewModelScope.launch {
            while (true) {
                loadChartData()
                kotlinx.coroutines.delay(30000)
            }
        }
    }

    fun loadChartData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                getChartDataUseCase.execute(_selectedChartType.value)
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

    fun selectChartType(chartType: ChartType) {
        _selectedChartType.value = chartType
        loadChartData()
    }

    fun refreshData() {
        loadChartData()
    }
}