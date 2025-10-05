package com.example.proyectomovil.ui.screen.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomovil.core.util.UserPreferences
import com.example.proyectomovil.data.repository.ExpensesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * ViewModel para la pantalla de Settings
 */
class SettingsViewModel(
    private val context: Context,
    private val repository: ExpensesRepository
) : ViewModel() {

    private val userPrefs = UserPreferences.getInstance(context)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadUserSettings()
    }

    /**
     * Carga la configuración del usuario
     */
    private fun loadUserSettings() {
        _uiState.update {
            it.copy(
                userName = userPrefs.getUserName() ?: "",
                userEmail = userPrefs.getUserEmail() ?: "",
                isDarkModeEnabled = userPrefs.isDarkModeEnabled(),
                isNotificationsEnabled = userPrefs.isNotificationsEnabled(),
                selectedLanguage = userPrefs.getLanguage()
            )
        }
    }

    /**
     * Actualiza el nombre del usuario
     */
    fun updateUserName(name: String) {
        userPrefs.saveUserName(name)
        _uiState.update { it.copy(userName = name) }
    }

    /**
     * Actualiza el email del usuario
     */
    fun updateUserEmail(email: String) {
        userPrefs.saveUserEmail(email)
        _uiState.update { it.copy(userEmail = email) }
    }

    /**
     * Cambia el modo oscuro
     */
    fun toggleDarkMode(enabled: Boolean) {
        userPrefs.setDarkMode(enabled)
        _uiState.update { it.copy(isDarkModeEnabled = enabled) }
    }

    /**
     * Cambia las notificaciones
     */
    fun toggleNotifications(enabled: Boolean) {
        userPrefs.setNotificationsEnabled(enabled)
        _uiState.update { it.copy(isNotificationsEnabled = enabled) }
    }

    /**
     * Cambia el idioma
     */
    fun changeLanguage(languageCode: String) {
        userPrefs.setLanguage(languageCode)
        _uiState.update { it.copy(selectedLanguage = languageCode) }
    }

    /**
     * Muestra el diálogo de exportar datos
     */
    fun showExportDialog() {
        _uiState.update { it.copy(showExportDialog = true) }
    }

    /**
     * Cierra el diálogo de exportar datos
     */
    fun dismissExportDialog() {
        _uiState.update {
            it.copy(
                showExportDialog = false,
                isExporting = false,
                exportSuccess = false
            )
        }
    }

    /**
     * Muestra el diálogo de cerrar sesión
     */
    fun showLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    /**
     * Cierra el diálogo de cerrar sesión
     */
    fun dismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    /**
     * Exporta los datos a un archivo CSV
     */
    fun exportData(onSuccess: (File) -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isExporting = true, error = null) }

                // Obtener todas las transacciones
                val transactions = repository.getAllTransactionsDomain().first()

                // Crear archivo CSV
                val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                val fileName = "gestor_gastos_$timestamp.csv"
                val file = File(context.getExternalFilesDir(null), fileName)

                FileWriter(file).use { writer ->
                    // Header
                    writer.append("Fecha,Tipo,Monto,Categoría,Nota\n")

                    // Datos
                    transactions.forEach { transaction ->
                        writer.append("${transaction.date},")
                        writer.append("${transaction.type},")
                        writer.append("${transaction.amount},")
                        writer.append("${transaction.category?.name ?: "Sin categoría"},")
                        writer.append("\"${transaction.note}\"\n")
                    }
                }

                _uiState.update {
                    it.copy(
                        isExporting = false,
                        exportSuccess = true
                    )
                }

                onSuccess(file)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        error = e.message ?: "Error al exportar datos"
                    )
                }
            }
        }
    }

    /**
     * Cierra sesión del usuario
     */
    fun logout(onLogoutComplete: () -> Unit) {
        // Limpiar preferencias
        userPrefs.clear()

        // Marcar que debe mostrar onboarding nuevamente
        // (el clear() ya resetea is_first_time a true)

        onLogoutComplete()
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
