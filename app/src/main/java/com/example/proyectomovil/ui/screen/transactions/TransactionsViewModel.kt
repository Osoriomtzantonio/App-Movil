package com.example.proyectomovil.ui.screen.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomovil.data.repository.ExpensesRepository
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth

/**
 * ViewModel para la pantalla de lista de transacciones
 */
class TransactionsViewModel(
    private val repository: ExpensesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    /**
     * Carga transacciones y categorías
     */
    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                // Combinar flujos de transacciones y categorías
                combine(
                    repository.getAllTransactionsDomain(),
                    repository.getAllCategoriesDomain()
                ) { transactions, categories ->
                    Pair(transactions, categories)
                }.collect { (transactions, categories) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            transactions = transactions,
                            availableCategories = categories
                        )
                    }
                    applyFilters()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar transacciones: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Cambia el mes seleccionado
     */
    fun changeMonth(month: YearMonth) {
        _uiState.update { it.copy(selectedMonth = month) }
        applyFilters()
    }

    /**
     * Cambia la categoría seleccionada
     */
    fun selectCategory(category: Category?) {
        _uiState.update { it.copy(selectedCategory = category) }
        applyFilters()
    }

    /**
     * Cambia el tipo de transacción seleccionado
     */
    fun selectType(type: Transaction.TransactionType?) {
        _uiState.update { it.copy(selectedType = type) }
        applyFilters()
    }

    /**
     * Actualiza el query de búsqueda
     */
    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    /**
     * Limpia todos los filtros
     */
    fun clearFilters() {
        _uiState.update {
            it.copy(
                selectedCategory = null,
                selectedType = null,
                searchQuery = ""
            )
        }
        applyFilters()
    }

    /**
     * Muestra/oculta el diálogo de filtros
     */
    fun toggleFilterDialog(show: Boolean) {
        _uiState.update { it.copy(showFilterDialog = show) }
    }

    /**
     * Aplica los filtros a la lista de transacciones
     */
    private fun applyFilters() {
        val state = _uiState.value
        var filtered = state.transactions

        // Filtrar por mes
        filtered = filtered.filter {
            YearMonth.from(it.date) == state.selectedMonth
        }

        // Filtrar por categoría
        state.selectedCategory?.let { category ->
            filtered = filtered.filter { it.category?.id == category.id }
        }

        // Filtrar por tipo
        state.selectedType?.let { type ->
            filtered = filtered.filter { it.type == type }
        }

        // Filtrar por búsqueda (nota o categoría)
        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.lowercase()
            filtered = filtered.filter {
                it.note?.lowercase()?.contains(query) == true ||
                it.category?.name?.lowercase()?.contains(query) == true
            }
        }

        // Ordenar por fecha descendente (más reciente primero)
        filtered = filtered.sortedByDescending { it.date }

        _uiState.update { it.copy(filteredTransactions = filtered) }
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
