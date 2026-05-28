package com.example.samsungmodule6praca5_6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.samsungmodule6praca5_6.ui.screens.LoginScreen
import com.example.samsungmodule6praca5_6.ui.screens.PrizeDetailScreen
import com.example.samsungmodule6praca5_6.ui.screens.PrizesScreen
import com.example.samsungmodule6praca5_6.ui.theme.SamsungModule6Praca5_6Theme
import com.example.samsungmodule6praca5_6.ui.viewmodel.LoginViewModel
import com.example.samsungmodule6praca5_6.ui.viewmodel.PrizeDetailViewModel
import com.example.samsungmodule6praca5_6.ui.viewmodel.PrizesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as NobelApp

        setContent {
            SamsungModule6Praca5_6Theme {
                val navController = rememberNavController()

                val loginViewModel = remember { LoginViewModel(app.loginUseCase) }
                val prizesViewModel = remember { PrizesViewModel(app.getPrizesUseCase) }
                val prizeDetailViewModel = remember { PrizeDetailViewModel(app.nobelRepository) }

                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onLoginSuccess = {
                                navController.navigate("prizes") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("prizes") {
                        PrizesScreen(
                            viewModel = prizesViewModel,
                            onPrizeClick = { year, category ->
                                navController.navigate("prize_detail/$year/$category")
                            }
                        )
                    }
                    composable(
                        route = "prize_detail/{year}/{category}",
                        arguments = listOf(
                            navArgument("year") { type = NavType.StringType },
                            navArgument("category") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val year = backStackEntry.arguments?.getString("year") ?: ""
                        val category = backStackEntry.arguments?.getString("category") ?: ""
                        PrizeDetailScreen(
                            year = year,
                            category = category,
                            viewModel = prizeDetailViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
