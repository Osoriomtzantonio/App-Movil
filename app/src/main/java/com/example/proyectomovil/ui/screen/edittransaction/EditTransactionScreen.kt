package com.example.proyectomovil.ui.screen.edittransaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectomovil.core.util.getViewModelFactory
import com.example.proyectomovil.domain.model.Transaction
import com.example.proyectomovil.ui.components.AmountField
import com.example.proyectomovil.ui.components.CategorySelectorDialog
import com.example.proyectomovil.ui.components.DatePickerField
import com.example.proyectomovil.ui.components.SimpleCategoryChip

/**
 * Pantalla para crear o editar una transacción
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionScreen(
    transactionId: Long,
    isNewTransaction: Boolean,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditTransactionViewModel = viewModel(
        factory = getViewModelFactory(
            LocalContext.current,
            transactionId,
            isNewTransaction
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar error en Snackbar
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isNewTransaction) "Nueva Transacción" else "Editar Transacción"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    if (!isNewTransaction) {
                        IconButton(
                            onClick = {
                                viewModel.deleteTransaction(onNavigateBack)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Campo de monto
                AmountField(
                    value = uiState.amount,
                    onValueChange = { viewModel.updateAmount(it) },
                    label = "Monto",
                    placeholder = "0.00",
                    isError = uiState.amountError != null,
                    errorMessage = uiState.amountError,
                    enabled = !uiState.isSaving
                )

                // Toggle Tipo de Transacción
                Text(
                    text = "Tipo de Transacción",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SegmentedButton(
                        selected = uiState.transactionType == Transaction.TransactionType.GASTO,
                        onClick = { viewModel.updateTransactionType(Transaction.TransactionType.GASTO) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        enabled = !uiState.isSaving
                    ) {
                        Text("Gasto")
                    }
                    SegmentedButton(
                        selected = uiState.transactionType == Transaction.TransactionType.INGRESO,
                        onClick = { viewModel.updateTransactionType(Transaction.TransactionType.INGRESO) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        enabled = !uiState.isSaving
                    ) {
                        Text("Ingreso")
                    }
                }

                // Selector de Categoría
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                if (uiState.selectedCategory != null) {
                    SimpleCategoryChip(
                        name = uiState.selectedCategory!!.name,
                        color = uiState.selectedCategory!!.color,
                        onClick = { viewModel.toggleCategoryDialog(true) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedButton(
                        onClick = { viewModel.toggleCategoryDialog(true) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isSaving
                    ) {
                        Text(
                            text = uiState.categoryError ?: "Seleccionar categoría",
                            color = if (uiState.categoryError != null)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Selector de Fecha
                DatePickerField(
                    selectedDate = uiState.date,
                    onDateClick = { viewModel.toggleDatePicker(true) },
                    enabled = !uiState.isSaving
                )

                // Campo de Nota
                OutlinedTextField(
                    value = uiState.note,
                    onValueChange = { viewModel.updateNote(it) },
                    label = { Text("Nota (opcional)") },
                    placeholder = { Text("Agrega una descripción...") },
                    maxLines = 3,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Botones de acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isSaving
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = { viewModel.saveTransaction(onNavigateBack) },
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isSaving && uiState.isValid()
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 8.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(if (isNewTransaction) "Guardar" else "Actualizar")
                    }
                }
            }
        }

        // Diálogo de selección de categoría
        if (uiState.showCategoryDialog) {
            CategorySelectorDialog(
                categories = uiState.availableCategories,
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = { viewModel.updateCategory(it) },
                onDismiss = { viewModel.toggleCategoryDialog(false) }
            )
        }

        // Date Picker Dialog
        if (uiState.showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = uiState.date.toEpochDay() * 86400000
            )

            androidx.compose.material3.DatePickerDialog(
                onDismissRequest = { viewModel.toggleDatePicker(false) },
                confirmButton = {
                    Button(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val selectedDate = java.time.Instant
                                    .ofEpochMilli(millis)
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toLocalDate()
                                viewModel.updateDate(selectedDate)
                            }
                        }
                    ) {
                        Text("Aceptar")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { viewModel.toggleDatePicker(false) }
                    ) {
                        Text("Cancelar")
                    }
                }
            ) {
                androidx.compose.material3.DatePicker(state = datePickerState)
            }
        }
    }
}
