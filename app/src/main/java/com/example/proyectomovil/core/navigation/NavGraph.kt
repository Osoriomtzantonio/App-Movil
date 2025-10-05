package com.example.proyectomovil.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

/**
 * NavGraph principal de la aplicación
 */
@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: Routes = Routes.Splash
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Pantalla de Splash
        composable<Routes.Splash> {
            com.example.proyectomovil.ui.screen.splash.SplashScreen(
                onNavigateToOnboarding = { navController.navigateToOnboarding() },
                onNavigateToHome = { navController.navigateToHome() },
                onNavigateToLogin = { navController.navigateToLogin() }
            )
        }

        // Pantalla de Onboarding
        composable<Routes.Onboarding> {
            com.example.proyectomovil.ui.screen.onboarding.OnboardingScreen(
                onNavigateToRegister = { navController.navigateToRegister() }
            )
        }

        // Pantalla de registro
        composable<Routes.Register> {
            com.example.proyectomovil.ui.screen.register.RegisterScreen(
                onNavigateToLogin = { navController.navigateToLogin() },
                onRegisterSuccess = { navController.navigateToHome() }
            )
        }

        // Pantalla de login
        composable<Routes.Login> {
            com.example.proyectomovil.ui.screen.login.LoginScreen(
                onNavigateToRegister = { navController.navigateToRegister() },
                onLoginSuccess = { navController.navigateToHome() }
            )
        }

        // Pantalla principal (Home)
        composable<Routes.Home> {
            com.example.proyectomovil.ui.screen.home.HomeScreen(
                onNavigateToTransactions = { navController.navigateToTransactions() },
                onNavigateToAddTransaction = { navController.navigateToEditTransaction() },
                onNavigateToSettings = { navController.navigateToSettings() },
                onNavigateToCategories = { navController.navigateToCategories() },
                onTransactionClick = { transactionId ->
                    navController.navigateToEditTransaction(
                        transactionId = transactionId,
                        isNewTransaction = false
                    )
                }
            )
        }

        // Pantalla de transacciones
        composable<Routes.Transactions> {
            com.example.proyectomovil.ui.screen.transactions.TransactionsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddTransaction = { navController.navigateToEditTransaction() },
                onTransactionClick = { transactionId ->
                    navController.navigateToEditTransaction(
                        transactionId = transactionId,
                        isNewTransaction = false
                    )
                }
            )
        }

        // Pantalla de editar/crear transacción
        composable<Routes.EditTransaction> { backStackEntry ->
            val args = backStackEntry.toRoute<Routes.EditTransaction>()
            com.example.proyectomovil.ui.screen.edittransaction.EditTransactionScreen(
                transactionId = args.transactionId,
                isNewTransaction = args.isNewTransaction,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Pantalla de categorías
        composable<Routes.Categories> {
            com.example.proyectomovil.ui.screen.categories.CategoriesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Pantalla de ajustes
        composable<Routes.Settings> {
            com.example.proyectomovil.ui.screen.settings.SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

/**
 * Placeholder temporal para las pantallas que aún no se han implementado
 */
@Composable
private fun PlaceholderScreen(title: String) {
    androidx.compose.foundation.layout.Box(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )
    }
}

// Extension functions para facilitar la navegación
fun NavHostController.navigateToOnboarding() {
    navigate(Routes.Onboarding) {
        popUpTo(Routes.Splash) { inclusive = true }
    }
}

fun NavHostController.navigateToHome() {
    navigate(Routes.Home) {
        popUpTo(0) { inclusive = true } // Limpia todo el back stack
    }
}

fun NavHostController.navigateToTransactions() {
    navigate(Routes.Transactions)
}

fun NavHostController.navigateToEditTransaction(
    transactionId: Long = 0L,
    isNewTransaction: Boolean = true
) {
    navigate(Routes.EditTransaction(transactionId, isNewTransaction))
}

@Suppress("unused")
fun NavHostController.navigateToCategories() {
    navigate(Routes.Categories)
}

fun NavHostController.navigateToSettings() {
    navigate(Routes.Settings)
}

@Suppress("unused")
fun NavHostController.navigateToRegister() {
    navigate(Routes.Register)
}

fun NavHostController.navigateToLogin() {
    navigate(Routes.Login) {
        popUpTo(Routes.Splash) { inclusive = true }
    }
}