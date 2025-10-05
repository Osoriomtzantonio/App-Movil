package com.example.proyectomovil.ui.screen.edittransaction

import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import java.time.LocalDate

/**
 * Estado de UI para la pantalla de editar/crear transacción
 */
data class EditTransactionUiState(
    val isLoading: Boolean = false,
    val transactionId: Long = 0L,
    val isNewTransaction: Boolean = true,

    // Campos del formulario
    val amount: String = "",
    val transactionType: Transaction.TransactionType = Transaction.TransactionType.GASTO,
    val selectedCategory: Category? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",

    // Datos auxiliares
    val availableCategories: List<Category> = emptyList(),

    // Validación
    val amountError: String? = null,
    val categoryError: String? = null,

    // Estados de UI
    val showCategoryDialog: Boolean = false,
    val showDatePicker: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
) {
    /**
     * Verifica si el formulario es válido
     */
    fun isValid(): Boolean {
        return amount.isNotBlank() &&
               amount.toDoubleOrNull() != null &&
               amount.toDouble() > 0 &&
               selectedCategory != null
    }

    /**
     * Obtiene el monto como Double
     */
    fun getAmountValue(): Double? {
        return amount.toDoubleOrNull()
    }
}
