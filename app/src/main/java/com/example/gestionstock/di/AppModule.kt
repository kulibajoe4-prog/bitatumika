package com.example.gestionstock.di

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import com.example.gestionstock.data.database.StockDatabase
import com.example.gestionstock.data.repository.StockRepositoryImpl
import com.example.gestionstock.data.repository.TransactionRepositoryImpl
import com.example.gestionstock.domain.repository.StockRepository
import com.example.gestionstock.domain.repository.TransactionRepository
import com.example.gestionstock.domain.usecase.*
import com.example.gestionstock.presentation.viewmodels.*

val appModule = module {
    
    // Database
    single { StockDatabase.getDatabase(get()) }
    single { get<StockDatabase>().stockDao() }
    single { get<StockDatabase>().transactionDao() }
    
    // Repositories
    single<StockRepository> { StockRepositoryImpl(get()) }
    single<TransactionRepository> { TransactionRepositoryImpl(get()) }
    
    // Use Cases
    single { GetAllStocksUseCase(get()) }
    single { AddStockUseCase(get()) }
    single { UpdateStockUseCase(get()) }
    single { DeleteStockUseCase(get()) }
    single { GetStockByIdUseCase(get()) }
    single { GetChartDataUseCase(get(), get()) }
    single { GetStockSummaryUseCase(get()) }
    single { GetDetailedAnalyticsUseCase(get(), get()) }
    
    // ViewModels
    viewModel { StockViewModel(get(), get(), get(), get(), get()) }
    viewModel { AccueilViewModel(get(), get()) }
    viewModel { GraphiqueViewModel(get()) }
    viewModel { StatiqueViewModel(get()) }
    viewModel { GraphiquesDetailsViewModel(get(), get()) }
}