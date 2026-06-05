package br.fiap.spacemining.ui.screens

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import br.fiap.spacemining.viewmodel.MarketplaceViewModel

@Composable
fun NavGraph(navController: NavHostController) {
    // ViewModel compartilhado entre MarketplaceScreen e LoteDetalheScreen
    val marketplaceViewModel: MarketplaceViewModel = viewModel()

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController = navController) }
        composable("login") { LoginScreen(navController = navController) }
        composable("signup") { SignUpScreen(navController = navController) }
        composable("forgot-password") { ForgotPasswordScreen(navController = navController) }
        composable("marketplace") {
            MarketplaceScreen(
                navController = navController,
                viewModel = marketplaceViewModel
            )
        }
        composable(route = "detalhe/{loteId}",
            arguments = listOf(navArgument("loteId") { type = NavType.StringType })) { entry ->
            LoteDetalheScreen(
                loteId = entry.arguments?.getString("loteId") ?: "",
                onVoltar = { navController.popBackStack() },
                viewModel = marketplaceViewModel,
                onAbrirDashboard = { loteId, loteNome ->
                    navController.navigate("telemetria/${loteId}/${loteNome}")
                }
            )
        }
        composable(route = "telemetria/{loteId}/{loteNome}",
            arguments = listOf(
                navArgument("loteId") { type = NavType.StringType },
                navArgument("loteNome") { type = NavType.StringType }
            )) { entry ->
            TelemetriaDashboardScreen(
                loteId = entry.arguments?.getString("loteId") ?: "",
                loteNome = entry.arguments?.getString("loteNome") ?: "",
                onVoltar = { navController.popBackStack() }
            )
        }
    }
}
