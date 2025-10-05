package com.example.proyectomovil.ui.screen.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomovil.data.repository.ExpensesRepository
import com.example.proyectomovil.domain.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de Categorías
 */
class CategoriesViewModel(
    private val repository: ExpensesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    /**
     * Carga todas las categorías y sus totales
     */
    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            repository.getAllCategoriesDomain()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Error al cargar categorías"
                        )
                    }
                }
                .collect { categories ->
                    // Calcular totales por categoría de forma síncrona
                    viewModelScope.launch {
                        try {
                            val transactions = repository.getAllTransactionsDomain().first()
                            val totals = calculateCategoryTotals(transactions)

                            _uiState.update {
                                it.copy(
                                    categories = categories,
                                    categoryTotals = totals,
                                    isLoading = false,
                                    error = null
                                )
                            }
                        } catch (e: Exception) {
                            _uiState.update {
                                it.copy(
                                    categories = categories,
                                    categoryTotals = emptyMap(),
                                    isLoading = false,
                                    error = null
                                )
                            }
                        }
                    }
                }
        }
    }

    /**
     * Calcula el total gastado por cada categoría
     */
    private fun calculateCategoryTotals(transactions: List<com.example.proyectomovil.domain.model.Transaction>): Map<Long, Double> {
        val totals = mutableMapOf<Long, Double>()

        // Filtrar solo gastos y agrupar por categoría
        transactions
            .filter { it.type == com.example.proyectomovil.domain.model.Transaction.TransactionType.GASTO }
            .groupBy { it.category?.id }
            .forEach { (categoryId, categoryTransactions) ->
                categoryId?.let {
                    totals[it] = categoryTransactions.sumOf { transaction -> transaction.amount }
                }
            }

        return totals
    }

    /**
     * Muestra el diálogo para agregar categoría
     */
    fun showAddDialog() {
        _uiState.update {
            it.copy(
                showAddDialog = true,
                categoryToEdit = null
            )
        }
    }

    /**
     * Muestra el diálogo para editar categoría
     */
    fun showEditDialog(category: Category) {
        _uiState.update {
            it.copy(
                showAddDialog = true,
                categoryToEdit = category
            )
        }
    }

    /**
     * Cierra el diálogo de agregar/editar
     */
    fun dismissAddDialog() {
        _uiState.update {
            it.copy(
                showAddDialog = false,
                categoryToEdit = null
            )
        }
    }

    /**
     * Muestra el diálogo de confirmación de eliminación
     */
    fun showDeleteDialog(category: Category) {
        _uiState.update {
            it.copy(
                showDeleteDialog = true,
                categoryToDelete = category
            )
        }
    }

    /**
     * Cierra el diálogo de eliminación
     */
    fun dismissDeleteDialog() {
        _uiState.update {
            it.copy(
                showDeleteDialog = false,
                categoryToDelete = null
            )
        }
    }

    /**
     * Guarda una categoría (nueva o editada)
     */
    fun saveCategory(name: String, color: Long, icon: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val categoryToEdit = _uiState.value.categoryToEdit

                if (categoryToEdit != null) {
                    // Editar categoría existente
                    val updatedCategory = categoryToEdit.copy(
                        name = name.trim(),
                        color = color,
                        icon = icon
                    )
                    repository.updateCategory(updatedCategory.toEntity())
                } else {
                    // Crear nueva categoría
                    val newCategory = Category(
                        id = 0L, // Room generará el ID
                        name = name.trim(),
                        icon = icon,
                        color = color
                    )
                    repository.insertCategory(newCategory.toEntity())
                }

                dismissAddDialog()
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message ?: "Error al guardar categoría")
                }
            }
        }
    }

    /**
     * Elimina una categoría
     */
    fun deleteCategory(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val category = _uiState.value.categoryToDelete ?: return@launch

                repository.deleteCategory(category.toEntity())
                dismissDeleteDialog()
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message ?: "Error al eliminar categoría")
                }
            }
        }
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
