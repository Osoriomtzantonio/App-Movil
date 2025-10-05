package com.example.proyectomovil.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction

/**
 * Fila de chips de filtro para categorías
 */
@Composable
fun CategoryFilterRow(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelected: (Category?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Chip "Todas"
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("Todas") }
            )
        }

        // Chips de categorías
        items(categories) { category ->
            FilterChip(
                selected = selectedCategory?.id == category.id,
                onClick = {
                    if (selectedCategory?.id == category.id) {
                        onCategorySelected(null)
                    } else {
                        onCategorySelected(category)
                    }
                },
                label = { Text(category.name) }
            )
        }
    }
}

/**
 * Fila de chips de filtro para tipo de transacción
 */
@Composable
fun TypeFilterRow(
    selectedType: Transaction.TransactionType?,
    onTypeSelected: (Transaction.TransactionType?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedType == null,
            onClick = { onTypeSelected(null) },
            label = { Text("Todos") }
        )

        FilterChip(
            selected = selectedType == Transaction.TransactionType.GASTO,
            onClick = {
                if (selectedType == Transaction.TransactionType.GASTO) {
                    onTypeSelected(null)
                } else {
                    onTypeSelected(Transaction.TransactionType.GASTO)
                }
            },
            label = { Text("Gastos") }
        )

        FilterChip(
            selected = selectedType == Transaction.TransactionType.INGRESO,
            onClick = {
                if (selectedType == Transaction.TransactionType.INGRESO) {
                    onTypeSelected(null)
                } else {
                    onTypeSelected(Transaction.TransactionType.INGRESO)
                }
            },
            label = { Text("Ingresos") }
        )
    }
}

/**
 * Chip para limpiar filtros
 */
@Composable
fun ClearFiltersChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        label = { Text("Limpiar filtros") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Limpiar filtros"
            )
        },
        modifier = modifier
    )
}
