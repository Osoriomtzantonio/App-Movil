package com.example.proyectomovil.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.proyectomovil.core.util.DateFormats.toDisplayString
import java.time.LocalDate

/**
 * Campo de selección de fecha con DatePicker
 */
@Composable
fun DatePickerField(
    selectedDate: LocalDate,
    onDateClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Fecha",
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = selectedDate.toDisplayString(),
        onValueChange = { },
        label = { Text(label) },
        readOnly = true,
        enabled = enabled,
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Seleccionar fecha"
            )
        },
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onDateClick() }
    )
}
