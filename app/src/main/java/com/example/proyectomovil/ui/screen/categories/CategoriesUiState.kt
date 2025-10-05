package com.example.proyectomovil.ui.screen.categories

import com.example.proyectomovil.domain.model.Category

/**
 * Estado de la pantalla de Categorías
 */
data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val categoryTotals: Map<Long, Double> = emptyMap(), // ID de categoría -> Total gastado
    val isLoading: Boolean = false,
    val error: String? = null,
    val showAddDialog: Boolean = false,
    val categoryToEdit: Category? = null,
    val showDeleteDialog: Boolean = false,
    val categoryToDelete: Category? = null
) {
    /**
     * Obtiene el total gastado en una categoría
     */
    fun getTotalForCategory(categoryId: Long): Double {
        return categoryTotals[categoryId] ?: 0.0
    }
}
