package com.example.proyectomovil.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.proyectomovil.core.design.CategoryYellow
import com.example.proyectomovil.core.design.GestorDeGastosTheme
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import java.time.LocalDate

/**
 * Item de transacción para mostrar en listas
 */
@Composable
fun TransactionItem(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono de categoría
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Círculo con color de categoría
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(transaction.category?.color ?: 0xFF9E9E9E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star, // TODO: mapear icon string a Icon
                        contentDescription = transaction.category?.name,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column {
                    Text(
                        text = transaction.category?.name ?: "Sin categoría",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = transaction.date.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!transaction.note.isNullOrBlank()) {
                        Text(
                            text = transaction.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Monto
            Text(
                text = "${if (transaction.type == Transaction.TransactionType.GASTO) "-" else "+"}$${String.format("%.2f", transaction.amount)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (transaction.type == Transaction.TransactionType.GASTO)
                    MaterialTheme.colorScheme.error
                else
                    Color(0xFF4CAF50) // Success color
            )
        }
    }
}

/**
 * Versión compacta del TransactionItem
 */
@Composable
fun TransactionItemCompact(
    categoryName: String,
    amount: Double,
    categoryColor: Long,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(categoryColor))
            )
            Text(
                text = categoryName,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = "$${String.format("%.2f", amount)}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionItemPreview() {
    GestorDeGastosTheme {
        val category = Category(
            id = 1,
            name = "Comida",
            icon = "restaurant",
            color = CategoryYellow.value.toLong()
        )
        val transaction = Transaction(
            id = 1,
            amount = 150.50,
            type = Transaction.TransactionType.GASTO,
            category = category,
            date = LocalDate.now(),
            note = "Almuerzo con amigos"
        )
        TransactionItem(
            transaction = transaction,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionItemCompactPreview() {
    GestorDeGastosTheme {
        TransactionItemCompact(
            categoryName = "Comida",
            amount = 1000.00,
            categoryColor = CategoryYellow.value.toLong()
        )
    }
}