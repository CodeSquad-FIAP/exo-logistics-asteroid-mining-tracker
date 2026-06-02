package br.fiap.spacemining.ui.screens

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController = navController) }
        composable("login") { LoginScreen(navController = navController) }
        composable("signup") { SignUpScreen(navController = navController) }
        composable("forgot-password") { ForgotPasswordScreen(navController = navController) }
        composable("marketplace") { MarketplaceScreen(navController = navController) }
        composable(route = "detalhe/{loteId}",
            arguments = listOf(navArgument("loteId") { type = NavType.StringType })) { entry ->
            LoteDetalheScreen(loteId = entry.arguments?.getString("loteId") ?: "",
                onVoltar = { navController.popBackStack() })
        }
    }
}
