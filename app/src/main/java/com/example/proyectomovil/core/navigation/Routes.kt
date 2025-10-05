package com.example.proyectomovil.core.navigation

import kotlinx.serialization.Serializable

/**
 * Rutas tipadas para la navegación usando Kotlin Serialization
 */
sealed interface Routes {

    @Serializable
    data object Splash : Routes

    @Serializable
    data object Onboarding : Routes

    @Serializable
    data object Register : Routes

    @Serializable
    data object Login : Routes

    @Serializable
    data object Home : Routes

    @Serializable
    data object Transactions : Routes

    @Serializable
    data class EditTransaction(
        val transactionId: Long = 0L,
        val isNewTransaction: Boolean = true
    ) : Routes

    @Serializable
    data object Categories : Routes

    @Serializable
    data object Settings : Routes
}

/**
 * Nombres de rutas como strings (para logs o referencia)
 */
object RouteNames {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val REGISTER = "register"
    const val LOGIN = "login"
    const val HOME = "home"
    const val TRANSACTIONS = "transactions"
    const val EDIT_TRANSACTION = "edit_transaction"
    const val CATEGORIES = "categories"
    const val SETTINGS = "settings"
}