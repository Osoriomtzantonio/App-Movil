package com.example.proyectomovil.ui.screen.settings

import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectomovil.core.util.ViewModelFactory

/**
 * Pantalla de Settings/Configuración
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar error si existe
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // Diálogo de exportar datos
    if (uiState.showExportDialog) {
        ExportDataDialog(
            isExporting = uiState.isExporting,
            exportSuccess = uiState.exportSuccess,
            onConfirm = {
                viewModel.exportData { file ->
                    // Compartir archivo usando Intent
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Exportar datos"))
                }
            },
            onDismiss = { viewModel.dismissExportDialog() }
        )
    }

    // Diálogo de cerrar sesión
    if (uiState.showLogoutDialog) {
        LogoutDialog(
            onConfirm = {
                viewModel.logout {
                    viewModel.dismissLogoutDialog()
                    onLogout()
                }
            },
            onDismiss = { viewModel.dismissLogoutDialog() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sección de perfil
            ProfileSection(
                userName = uiState.userName,
                userEmail = uiState.userEmail,
                onUserNameChange = { viewModel.updateUserName(it) },
                onUserEmailChange = { viewModel.updateUserEmail(it) }
            )

            Divider()

            // Sección de preferencias
            PreferencesSection(
                isDarkModeEnabled = uiState.isDarkModeEnabled,
                isNotificationsEnabled = uiState.isNotificationsEnabled,
                selectedLanguage = uiState.selectedLanguage,
                onDarkModeToggle = { viewModel.toggleDarkMode(it) },
                onNotificationsToggle = { viewModel.toggleNotifications(it) },
                onLanguageChange = { viewModel.changeLanguage(it) }
            )

            Divider()

            // Sección de datos
            DataSection(
                onExportData = { viewModel.showExportDialog() }
            )

            Divider()

            // Sección de información
            InfoSection()

            Divider()

            // Botón de cerrar sesión
            OutlinedButton(
                onClick = { viewModel.showLogoutDialog() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.ExitToApp,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Cerrar sesión")
            }

            // Versión de la app
            Text(
                text = "Versión 1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

/**
 * Sección de perfil del usuario
 */
@Composable
private fun ProfileSection(
    userName: String,
    userEmail: String,
    onUserNameChange: (String) -> Unit,
    onUserEmailChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingName by remember { mutableStateOf(false) }
    var editingEmail by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf(userName) }
    var tempEmail by remember { mutableStateOf(userEmail) }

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
            Text(
                text = "Perfil",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Nombre
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.padding(8.dp))

                if (editingName) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            onUserNameChange(tempName)
                            editingName = false
                        }
                    ) {
                        Text("OK")
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                tempName = userName
                                editingName = true
                            }
                    ) {
                        Text(
                            text = "Nombre",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = userName.ifEmpty { "Sin nombre" },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // Email
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.padding(8.dp))

                if (editingEmail) {
                    OutlinedTextField(
                        value = tempEmail,
                        onValueChange = { tempEmail = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            onUserEmailChange(tempEmail)
                            editingEmail = false
                        }
                    ) {
                        Text("OK")
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                tempEmail = userEmail
                                editingEmail = true
                            }
                    ) {
                        Text(
                            text = "Email",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = userEmail.ifEmpty { "Sin email" },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sección de preferencias
 */
@Composable
private fun PreferencesSection(
    isDarkModeEnabled: Boolean,
    isNotificationsEnabled: Boolean,
    selectedLanguage: String,
    onDarkModeToggle: (Boolean) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showLanguageMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Preferencias",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Modo oscuro
        SettingRow(
            title = "Modo oscuro",
            subtitle = if (isDarkModeEnabled) "Activado" else "Desactivado"
        ) {
            Switch(
                checked = isDarkModeEnabled,
                onCheckedChange = onDarkModeToggle
            )
        }

        // Notificaciones
        SettingRow(
            title = "Notificaciones",
            subtitle = if (isNotificationsEnabled) "Activadas" else "Desactivadas"
        ) {
            Switch(
                checked = isNotificationsEnabled,
                onCheckedChange = onNotificationsToggle
            )
        }

        // Idioma
        SettingRow(
            title = "Idioma",
            subtitle = when (selectedLanguage) {
                "es" -> "Español"
                "en" -> "English"
                else -> "Español"
            },
            onClick = { showLanguageMenu = true }
        ) {
            DropdownMenu(
                expanded = showLanguageMenu,
                onDismissRequest = { showLanguageMenu = false }
            ) {
                Language.entries.forEach { language ->
                    DropdownMenuItem(
                        text = { Text(language.displayName) },
                        onClick = {
                            onLanguageChange(language.code)
                            showLanguageMenu = false
                        }
                    )
                }
            }
        }
    }
}

/**
 * Sección de datos
 */
@Composable
private fun DataSection(
    onExportData: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Datos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        SettingRow(
            title = "Exportar datos",
            subtitle = "Descargar tus datos en CSV",
            onClick = onExportData
        ) {
            Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Sección de información
 */
@Composable
private fun InfoSection(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Información",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        SettingRow(
            title = "Acerca de",
            subtitle = "Gestor de Gastos v1.0.0"
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }

        SettingRow(
            title = "Privacidad & Políticas",
            subtitle = "Consulta nuestras políticas"
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Fila de configuración reutilizable
 */
@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        trailing()
    }
}

/**
 * Diálogo de exportar datos
 */
@Composable
private fun ExportDataDialog(
    isExporting: Boolean,
    exportSuccess: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            if (isExporting) {
                CircularProgressIndicator()
            } else {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null
                )
            }
        },
        title = {
            Text(
                text = when {
                    isExporting -> "Exportando..."
                    exportSuccess -> "¡Exportación exitosa!"
                    else -> "Exportar datos"
                }
            )
        },
        text = {
            Text(
                text = when {
                    isExporting -> "Por favor espera mientras se exportan tus datos."
                    exportSuccess -> "Tus datos se han exportado correctamente. Ahora puedes compartir el archivo."
                    else -> "¿Deseas exportar todas tus transacciones a un archivo CSV?"
                }
            )
        },
        confirmButton = {
            if (!isExporting) {
                TextButton(onClick = if (exportSuccess) onDismiss else onConfirm) {
                    Text(if (exportSuccess) "Cerrar" else "Exportar")
                }
            }
        },
        dismissButton = {
            if (!isExporting && !exportSuccess) {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

/**
 * Diálogo de cerrar sesión
 */
@Composable
private fun LogoutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.ExitToApp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text("¿Cerrar sesión?")
        },
        text = {
            Text("Se borrarán todos los datos guardados localmente. Esta acción no se puede deshacer.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Cerrar sesión",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
