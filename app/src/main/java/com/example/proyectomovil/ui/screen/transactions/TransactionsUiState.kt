package com.example.proyectomovil.ui.screen.transactions

import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import java.time.YearMonth

/**
 * Estado de UI para la pantalla de lista de transacciones
 */
data class TransactionsUiState(
    val isLoading: Boolean = false,
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),

    // Filtros
    val selectedMonth: YearMonth = YearMonth.now(),
    val selectedCategory: Category? = null,
    val selectedType: Transaction.TransactionType? = null,
    val searchQuery: String = "",

    // Datos auxiliares
    val availableCategories: List<Category> = emptyList(),

    // Estados
    val showFilterDialog: Boolean = false,
    val error: String? = null
) {
    /**
     * Cuenta total de transacciones filtradas
     */
    fun getFilteredCount(): Int = filteredTransactions.size

    /**
     * Suma total de gastos filtrados
     */
    fun getTotalExpenses(): Double {
        return filteredTransactions
            .filter { it.type == Transaction.TransactionType.GASTO }
            .sumOf { it.amount }
    }

    /**
     * Suma total de ingresos filtrados
     */
    fun getTotalIncome(): Double {
        return filteredTransactions
            .filter { it.type == Transaction.TransactionType.INGRESO }
            .sumOf { it.amount }
    }

    /**
     * Balance total (ingresos - gastos)
     */
    fun getBalance(): Double = getTotalIncome() - getTotalExpenses()

    /**
     * Verifica si hay filtros activos
     */
    fun hasActiveFilters(): Boolean {
        return selectedCategory != null ||
               selectedType != null ||
               searchQuery.isNotBlank()
    }
}
