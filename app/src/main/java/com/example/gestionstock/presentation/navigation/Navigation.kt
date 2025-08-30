package com.example.gestionstock.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gestionstock.presentation.screens.*

@Composable
fun Navigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "accueil"
    ) {
        composable("accueil") {
            AccueilScreen(
                onNavigateToGraphiques = {
                    navController.navigate("graphiques")
                },
                onNavigateToStock = {
                    navController.navigate("stock")
                }
            )
        }
        
        composable("stock") {
            StockScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("graphiques") {
            GraphiqueScreen()
        }
        
        composable("statique") {
            StatiqueScreen(
                onNavigateToDetails = {
                    navController.navigate("graphiques_details")
                }
            )
        }
        
        composable("graphiques_details") {
            GraphiquesDetailsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}