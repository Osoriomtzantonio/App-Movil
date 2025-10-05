package com.example.proyectomovil.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectomovil.core.design.GestorDeGastosTheme
import com.example.proyectomovil.core.util.getViewModelFactory
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import com.example.proyectomovil.ui.components.*
import java.time.LocalDate

/**
 * Pantalla principal (Home) de la aplicación
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToTransactions: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCategories: () -> Unit = {},
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = LocalContext.current.getViewModelFactory()
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text("Gestor de Gastos") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configuración"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddTransaction,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar transacción"
                )
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                LoadingState()
            }
            uiState.error != null -> {
                ErrorContent(
                    error = uiState.error!!,
                    onRetry = { viewModel.loadData() }
                )
            }
            !uiState.hasData() -> {
                EmptyTransactionsState(
                    onAddTransaction = onNavigateToAddTransaction
                )
            }
            else -> {
                HomeContent(
                    uiState = uiState,
                    onMonthChange = { viewModel.changeMonth(it) },
                    onToggleBalanceVisibility = { viewModel.toggleBalanceVisibility() },
                    onBalanceViewChange = { viewModel.changeBalanceView(it) },
                    onTransactionClick = onTransactionClick,
                    onNavigateToTransactions = onNavigateToTransactions,
                    onNavigateToCategories = onNavigateToCategories,
                    modifier = modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onMonthChange: (java.time.YearMonth) -> Unit,
    onToggleBalanceVisibility: () -> Unit,
    onBalanceViewChange: (BalanceView) -> Unit,
    onTransactionClick: (Long) -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToCategories: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header con saludo
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = uiState.getGreetingMessage(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                // TODO: Agregar badge de Premium si aplica
            }
        }

        // Tarjeta de balance
        item {
            BalanceCard(
                balance = uiState.balance,
                totalIncome = uiState.totalIncome,
                totalExpense = uiState.totalExpense,
                isBalanceVisible = uiState.isBalanceVisible,
                onToggleVisibility = onToggleBalanceVisibility,
                selectedView = uiState.selectedBalanceView,
                onViewChange = onBalanceViewChange
            )
        }

        // Selector de mes
        item {
            MonthSelector(
                currentMonth = uiState.currentMonth,
                onMonthChange = onMonthChange
            )
        }

        // Gráfica de gastos por categoría
        if (uiState.expensesByCategory.isNotEmpty()) {
            item {
                ExpensesByCategoryCard(
                    pieChartData = uiState.getPieChartData(),
                    onNavigateToCategories = onNavigateToCategories
                )
            }
        }

        // Resumen de gastos e ingresos del mes
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Gastos",
                    amount = uiState.totalExpense,
                    subtitle = "Egresos del mes",
                    isExpense = true,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Ingresos",
                    amount = uiState.totalIncome,
                    subtitle = "Ingresos del mes",
                    isExpense = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Transacciones recientes
        if (uiState.recentTransactions.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transacciones recientes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(onClick = onNavigateToTransactions) {
                        Text("Ver todas")
                    }
                }
            }

            items(uiState.recentTransactions) { transaction ->
                TransactionItem(
                    transaction = transaction,
                    onClick = { onTransactionClick(transaction.id) }
                )
            }
        }
    }
}

/**
 * Card de gastos por categoría con gráfica de pastel
 */
@Composable
private fun ExpensesByCategoryCard(
    pieChartData: List<PieChartData>,
    onNavigateToCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gastos por categoría",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                TextButton(onClick = onNavigateToCategories) {
                    Text("Gestionar")
                }
            }

            // Gráfico de pastel con leyenda
            if (pieChartData.isNotEmpty()) {
                PieChart(
                    data = pieChartData,
                    showLabels = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "No hay gastos registrados este mes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

/**
 * Fila de categoría con monto y porcentaje
 */
@Composable
private fun CategoryExpenseRow(
    category: Category,
    amount: Double,
    percentage: Double,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SimpleCategoryChip(
            name = category.name,
            color = category.color,
            icon = category.icon,
            modifier = Modifier.weight(1f)
        )

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "$${String.format("%.2f", amount)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${String.format("%.1f", percentage)}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Card de resumen (gastos o ingresos)
 */
@Composable
private fun SummaryCard(
    title: String,
    amount: Double,
    subtitle: String,
    isExpense: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isExpense)
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else
                MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$${String.format("%,.2f", amount)}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (isExpense)
                    MaterialTheme.colorScheme.error
                else
                    androidx.compose.ui.graphics.Color(0xFF4CAF50)
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Contenido de error con botón de reintentar
 */
@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = error,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    GestorDeGastosTheme {
        // Preview con datos dummy
        val dummyCategory = Category(1, "Comida", "restaurant", 0xFFFFC107)
        val dummyTransaction = Transaction(
            id = 1,
            amount = 150.0,
            type = Transaction.TransactionType.GASTO,
            category = dummyCategory,
            date = LocalDate.now(),
            note = "Almuerzo"
        )

        val dummyState = HomeUiState(
            isLoading = false,
            balance = 5470.0,
            totalIncome = 18360.0,
            totalExpense = 12890.0,
            recentTransactions = listOf(dummyTransaction),
            expensesByCategory = mapOf(dummyCategory to 1000.0),
            userName = "Juan"
        )

        HomeContent(
            uiState = dummyState,
            onMonthChange = {},
            onToggleBalanceVisibility = {},
            onBalanceViewChange = {},
            onTransactionClick = {},
            onNavigateToTransactions = {}
        )
    }
}