package com.example.proyectomovil.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.proyectomovil.core.design.GestorDeGastosTheme

/**
 * Estado vacío genérico con mensaje, icono y acción opcional
 */
@Composable
fun EmptyState(
    title: String,
    message: String,
    icon: @Composable () -> Unit,
    actionButton: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icono
        Box(
            modifier = Modifier
                .size(120.dp)
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        // Título
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Mensaje
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        if (actionButton != null) {
            Spacer(modifier = Modifier.height(24.dp))
            actionButton()
        }
    }
}

/**
 * Estado vacío específico para transacciones
 */
@Composable
fun EmptyTransactionsState(
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    EmptyState(
        title = "No hay transacciones",
        message = "¡Comienza a registrar tus gastos e ingresos para tener un mejor control de tus finanzas!",
        icon = {
            Icon(
                imageVector = Icons.Filled.List,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
        },
        actionButton = {
            Button(
                onClick = onAddTransaction,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Agregar primer gasto")
            }
        },
        modifier = modifier
    )
}

/**
 * Estado vacío específico para categorías
 */
@Composable
fun EmptyCategoriesState(
    onAddCategory: () -> Unit,
    modifier: Modifier = Modifier
) {
    EmptyState(
        title = "No hay categorías",
        message = "Agrega categorías para organizar mejor tus gastos e ingresos.",
        icon = {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
        },
        actionButton = {
            Button(
                onClick = onAddCategory,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Agregar categoría")
            }
        },
        modifier = modifier
    )
}

/**
 * Estado de búsqueda sin resultados
 */
@Composable
fun NoResultsState(
    query: String,
    modifier: Modifier = Modifier
) {
    EmptyState(
        title = "Sin resultados",
        message = "No se encontraron transacciones que coincidan con \"$query\"",
        icon = {
            Text(
                text = "🔍",
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(16.dp)
            )
        },
        modifier = modifier
    )
}

/**
 * Estado de carga
 */
@Composable
fun LoadingState(
    message: String = "Cargando...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyStatesPreview() {
    GestorDeGastosTheme {
        EmptyTransactionsState(
            onAddTransaction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyCategoriesStatePreview() {
    GestorDeGastosTheme {
        EmptyCategoriesState(
            onAddCategory = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NoResultsStatePreview() {
    GestorDeGastosTheme {
        NoResultsState(
            query = "comida"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingStatePreview() {
    GestorDeGastosTheme {
        LoadingState()
    }
}