package com.example.proyectomovil.core.util

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.proyectomovil.data.local.AppDatabase
import com.example.proyectomovil.data.repository.ExpensesRepository
import com.example.proyectomovil.domain.usecase.AddTransaction
import com.example.proyectomovil.domain.usecase.GetMonthlySummary
import com.example.proyectomovil.ui.screen.home.HomeViewModel
import com.example.proyectomovil.ui.screen.edittransaction.EditTransactionViewModel
import com.example.proyectomovil.ui.screen.transactions.TransactionsViewModel
import com.example.proyectomovil.ui.screen.categories.CategoriesViewModel
import com.example.proyectomovil.ui.screen.settings.SettingsViewModel
import com.example.proyectomovil.ui.screen.register.RegisterViewModel
import com.example.proyectomovil.ui.screen.login.LoginViewModel

/**
 * Factory para crear ViewModels con dependencias
 */
class ViewModelFactory(
    private val context: Context,
    private val transactionId: Long = 0L,
    private val isNewTransaction: Boolean = true
) : ViewModelProvider.Factory {

    private val database by lazy { AppDatabase.getDatabase(context) }
    private val repository by lazy {
        ExpensesRepository(
            transactionDao = database.transactionDao(),
            categoryDao = database.categoryDao()
        )
    }
    private val userDao by lazy { database.userDao() }
    private val userPreferences by lazy { UserPreferences.getInstance(context) }
    private val getMonthlySummary by lazy { GetMonthlySummary(repository) }
    private val addTransaction by lazy { AddTransaction(repository) }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(repository, getMonthlySummary) as T
            }
            modelClass.isAssignableFrom(EditTransactionViewModel::class.java) -> {
                EditTransactionViewModel(
                    repository = repository,
                    addTransactionUseCase = addTransaction,
                    transactionId = transactionId,
                    isNewTransaction = isNewTransaction
                ) as T
            }
            modelClass.isAssignableFrom(TransactionsViewModel::class.java) -> {
                TransactionsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CategoriesViewModel::class.java) -> {
                CategoriesViewModel(repository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(context, repository) as T
            }
            modelClass.isAssignableFrom(RegisterViewModel::class.java) -> {
                RegisterViewModel(userDao, userPreferences) as T
            }
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(userDao, userPreferences) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

/**
 * Extension function para obtener el ViewModelFactory desde un Context
 */
fun Context.getViewModelFactory(): ViewModelFactory {
    return ViewModelFactory(this.applicationContext)
}

/**
 * Extension function para obtener el ViewModelFactory con parámetros de transacción
 */
fun getViewModelFactory(
    context: Context,
    transactionId: Long,
    isNewTransaction: Boolean
): ViewModelFactory {
    return ViewModelFactory(
        context.applicationContext,
        transactionId,
        isNewTransaction
    )
}