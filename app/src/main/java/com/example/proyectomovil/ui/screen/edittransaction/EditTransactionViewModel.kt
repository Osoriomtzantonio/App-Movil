package com.example.proyectomovil.ui.screen.edittransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomovil.data.repository.ExpensesRepository
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import com.example.proyectomovil.domain.usecase.AddTransaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * ViewModel para la pantalla de editar/crear transacción
 */
class EditTransactionViewModel(
    private val repository: ExpensesRepository,
    private val addTransactionUseCase: AddTransaction,
    private val transactionId: Long,
    private val isNewTransaction: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        EditTransactionUiState(
            transactionId = transactionId,
            isNewTransaction = isNewTransaction
        )
    )
    val uiState: StateFlow<EditTransactionUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
        if (!isNewTransaction && transactionId != 0L) {
            loadTransaction()
        }
    }

    /**
     * Carga las categorías disponibles
     */
    private fun loadCategories() {
        viewModelScope.launch {
            try {
                repository.getAllCategoriesDomain().collect { categories ->
                    // Si no hay categorías, crear las por defecto
                    if (categories.isEmpty()) {
                        createDefaultCategories()
                    } else {
                        _uiState.update { it.copy(availableCategories = categories) }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al cargar categorías: ${e.message}") }
            }
        }
    }

    /**
     * Crea categorías por defecto
     */
    private suspend fun createDefaultCategories() {
        val defaultCategories = listOf(
            Category(id = 0, name = "Comida", icon = "restaurant", color = 0xFFFFC107),
            Category(id = 0, name = "Transporte", icon = "directions_car", color = 0xFF4CAF50),
            Category(id = 0, name = "Casa", icon = "home", color = 0xFFCDDC39),
            Category(id = 0, name = "Salud", icon = "local_hospital", color = 0xFFF44336),
            Category(id = 0, name = "Entretenimiento", icon = "movie", color = 0xFF9C27B0),
            Category(id = 0, name = "Educación", icon = "school", color = 0xFF2196F3),
            Category(id = 0, name = "Ropa", icon = "shopping_bag", color = 0xFFE91E63),
            Category(id = 0, name = "Otros", icon = "more_horiz", color = 0xFF9E9E9E)
        )

        defaultCategories.forEach { category ->
            repository.insertCategory(category.toEntity())
        }
    }

    /**
     * Carga la transacción a editar
     */
    private fun loadTransaction() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val transaction = repository.getTransactionByIdDomain(transactionId)
                if (transaction != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            amount = transaction.amount.toString(),
                            transactionType = transaction.type,
                            selectedCategory = transaction.category,
                            date = transaction.date,
                            note = transaction.note ?: ""
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Transacción no encontrada"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar transacción: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Actualiza el monto
     */
    fun updateAmount(amount: String) {
        _uiState.update {
            it.copy(
                amount = amount,
                amountError = null
            )
        }
    }

    /**
     * Actualiza el tipo de transacción
     */
    fun updateTransactionType(type: Transaction.TransactionType) {
        _uiState.update { it.copy(transactionType = type) }
    }

    /**
     * Actualiza la categoría seleccionada
     */
    fun updateCategory(category: Category) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                categoryError = null,
                showCategoryDialog = false
            )
        }
    }

    /**
     * Actualiza la fecha
     */
    fun updateDate(date: LocalDate) {
        _uiState.update {
            it.copy(
                date = date,
                showDatePicker = false
            )
        }
    }

    /**
     * Actualiza la nota
     */
    fun updateNote(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    /**
     * Muestra/oculta el diálogo de categorías
     */
    fun toggleCategoryDialog(show: Boolean) {
        _uiState.update { it.copy(showCategoryDialog = show) }
    }

    /**
     * Muestra/oculta el date picker
     */
    fun toggleDatePicker(show: Boolean) {
        _uiState.update { it.copy(showDatePicker = show) }
    }

    /**
     * Valida el formulario
     */
    private fun validateForm(): Boolean {
        val state = _uiState.value
        var isValid = true

        if (state.amount.isBlank() || state.getAmountValue() == null || state.getAmountValue()!! <= 0) {
            _uiState.update { it.copy(amountError = "Ingresa un monto válido mayor a 0") }
            isValid = false
        }

        if (state.selectedCategory == null) {
            _uiState.update { it.copy(categoryError = "Selecciona una categoría") }
            isValid = false
        }

        return isValid
    }

    /**
     * Guarda la transacción
     */
    fun saveTransaction(onSuccess: () -> Unit) {
        if (!validateForm()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            try {
                val state = _uiState.value
                val transaction = Transaction(
                    id = if (isNewTransaction) 0L else transactionId,
                    amount = state.getAmountValue()!!,
                    type = state.transactionType,
                    category = state.selectedCategory,
                    date = state.date,
                    note = state.note.ifBlank { null }
                )

                val result = addTransactionUseCase(transaction)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveSuccess = true
                        )
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = result.exceptionOrNull()?.message ?: "Error al guardar"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Elimina la transacción (solo para edición)
     */
    fun deleteTransaction(onSuccess: () -> Unit) {
        if (isNewTransaction) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            try {
                repository.deleteTransactionById(transactionId)
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = "Error al eliminar: ${e.message}"
                    )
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
