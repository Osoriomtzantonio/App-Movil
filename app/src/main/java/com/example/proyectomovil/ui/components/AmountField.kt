package com.example.proyectomovil.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.proyectomovil.core.design.GestorDeGastosTheme
import java.text.NumberFormat
import java.util.Locale

/**
 * Campo de texto especializado para ingresar montos monetarios
 */
@Composable
fun AmountField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Monto",
    placeholder: String = "$0.00",
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            // Permitir solo números y un punto decimal
            if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                onValueChange(newValue)
            }
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Text(
                text = "$",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        isError = isError,
        supportingText = if (isError && errorMessage != null) {
            { Text(errorMessage) }
        } else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        singleLine = true,
        enabled = enabled,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            textAlign = TextAlign.Start
        )
    )
}

/**
 * Formatea un Double como string de moneda
 */
fun Double.toCurrencyString(): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(this)
}

/**
 * Convierte un string de monto a Double
 */
fun String.toAmountDouble(): Double? {
    return this.toDoubleOrNull()
}

/**
 * Valida si un string es un monto válido
 */
fun String.isValidAmount(): Boolean {
    val amount = this.toAmountDouble()
    return amount != null && amount > 0
}

@Preview(showBackground = true)
@Composable
fun AmountFieldPreview() {
    GestorDeGastosTheme {
        AmountField(
            value = "100.50",
            onValueChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AmountFieldErrorPreview() {
    GestorDeGastosTheme {
        AmountField(
            value = "",
            onValueChange = {},
            isError = true,
            errorMessage = "El monto es requerido"
        )
    }
}