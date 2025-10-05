package com.example.proyectomovil.ui.screen.settings

/**
 * Estado de la pantalla de Settings
 */
data class SettingsUiState(
    val userName: String = "",
    val userEmail: String = "",
    val isDarkModeEnabled: Boolean = false,
    val isNotificationsEnabled: Boolean = true,
    val selectedLanguage: String = "es", // "es" = Español, "en" = English
    val showExportDialog: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val isExporting: Boolean = false,
    val exportSuccess: Boolean = false,
    val error: String? = null
)

/**
 * Opciones de idioma disponibles
 */
enum class Language(val code: String, val displayName: String) {
    SPANISH("es", "Español"),
    ENGLISH("en", "English")
}
