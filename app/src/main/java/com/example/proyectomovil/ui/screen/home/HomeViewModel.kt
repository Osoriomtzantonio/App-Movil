package com.example.proyectomovil.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomovil.data.repository.ExpensesRepository
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.usecase.GetMonthlySummary
import com.example.proyectomovil.ui.components.BalanceView
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth

/**
 * ViewModel para la pantalla Home
 */
class HomeViewModel(
    private val repository: ExpensesRepository,
    private val getMonthlySummary: GetMonthlySummary
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    /**
     * Carga los datos del mes actual
     */
    fun loadData() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }

                val currentMonth = _uiState.value.currentMonth

                // Obtener resumen mensual
                getMonthlySummary(currentMonth)
                    .catch { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = e.message ?: "Error al cargar datos"
                            )
                        }
                    }
                    .collect { summary ->
                        // Obtener transacciones recientes (últimas 5)
                        repository.getAllTransactionsDomain()
                            .first()
                            .let { allTransactions ->
                                // Filtrar por mes actual y tomar las 5 más recientes
                                val recentTransactions = allTransactions
                                    .filter { transaction ->
                                        YearMonth.from(transaction.date) == currentMonth
                                    }
                                    .sortedByDescending { it.date }
                                    .take(5)

                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        balance = summary.balance,
                                        totalIncome = summary.totalIncomes,
                                        totalExpense = summary.totalExpenses,
                                        expensesByCategory = summary.expensesByCategory,
                                        recentTransactions = recentTransactions,
                                        error = null
                                    )
                                }
                            }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
            }
        }
    }

    /**
     * Cambia el mes actual y recarga los datos
     */
    fun changeMonth(newMonth: YearMonth) {
        _uiState.update { it.copy(currentMonth = newMonth) }
        loadData()
    }

    /**
     * Alterna la visibilidad del balance
     */
    fun toggleBalanceVisibility() {
        _uiState.update {
            it.copy(isBalanceVisible = !it.isBalanceVisible)
        }
    }

    /**
     * Cambia la vista entre ingresos y egresos
     */
    fun changeBalanceView(view: BalanceView) {
        _uiState.update {
            it.copy(selectedBalanceView = view)
        }
    }

    /**
     * Actualiza el nombre del usuario
     */
    fun updateUserName(name: String) {
        _uiState.update {
            it.copy(userName = name)
        }
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }
}