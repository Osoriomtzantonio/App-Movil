package com.example.proyectomovil.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectomovil.core.design.GestorDeGastosTheme

/**
 * Tarjeta principal de balance que muestra el balance actual,
 * toggle entre ingresos/egresos, y opción de mostrar/ocultar balance
 */
@Composable
fun BalanceCard(
    balance: Double,
    totalIncome: Double,
    totalExpense: Double,
    isBalanceVisible: Boolean,
    onToggleVisibility: () -> Unit,
    selectedView: BalanceView,
    onViewChange: (BalanceView) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Active Balance con icono de visibilidad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Active Balance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(
                    onClick = onToggleVisibility,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isBalanceVisible)
                            Icons.Filled.Check
                        else
                            Icons.Filled.Close,
                        contentDescription = if (isBalanceVisible)
                            "Ocultar balance"
                        else
                            "Mostrar balance",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Balance principal
            AnimatedVisibility(visible = isBalanceVisible) {
                Text(
                    text = "$${String.format("%,.2f", balance)}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = !isBalanceVisible) {
                Text(
                    text = "$****.**",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Toggle Ingresos/Egresos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BalanceViewButton(
                    text = "Ingresos",
                    isSelected = selectedView == BalanceView.INCOME,
                    onClick = { onViewChange(BalanceView.INCOME) },
                    modifier = Modifier.weight(1f)
                )

                BalanceViewButton(
                    text = "Egresos",
                    isSelected = selectedView == BalanceView.EXPENSE,
                    onClick = { onViewChange(BalanceView.EXPENSE) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Mostrar el monto correspondiente
            when (selectedView) {
                BalanceView.INCOME -> {
                    Text(
                        text = "Total ingresos: $${String.format("%,.2f", totalIncome)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF4CAF50)
                    )
                }
                BalanceView.EXPENSE -> {
                    Text(
                        text = "Total egresos: $${String.format("%,.2f", totalExpense)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * Botón para toggle entre vistas de balance
 */
@Composable
private fun BalanceViewButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected)
                MaterialTheme.colorScheme.onPrimary
            else
                MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

enum class BalanceView {
    INCOME,
    EXPENSE
}

@Preview(showBackground = true)
@Composable
fun BalanceCardPreview() {
    GestorDeGastosTheme {
        var isVisible by remember { mutableStateOf(true) }
        var selectedView by remember { mutableStateOf(BalanceView.INCOME) }

        Column(modifier = Modifier.padding(16.dp)) {
            BalanceCard(
                balance = 156890.00,
                totalIncome = 18360.00,
                totalExpense = 12890.00,
                isBalanceVisible = isVisible,
                onToggleVisibility = { isVisible = !isVisible },
                selectedView = selectedView,
                onViewChange = { selectedView = it }
            )
        }
    }
}