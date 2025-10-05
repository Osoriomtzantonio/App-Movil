package com.example.proyectomovil.ui.screen.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomovil.core.util.UserPreferences
import com.example.proyectomovil.data.local.dao.UserDao
import com.example.proyectomovil.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null) }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, confirmPasswordError = null) }
    }

    fun register(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value

            // Validaciones
            if (!validateFields()) {
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Verificar si el email ya está registrado
                val emailExists = userDao.isEmailRegistered(state.email) > 0
                if (emailExists) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = "Este correo ya está registrado"
                        )
                    }
                    return@launch
                }

                // Crear nuevo usuario
                val newUser = User(
                    name = state.name.trim(),
                    email = state.email.trim().lowercase(),
                    password = state.password // En producción debería estar hasheada
                )

                val userId = userDao.insert(newUser.toEntity())

                // Guardar sesión
                userPreferences.saveUserId(userId)
                userPreferences.saveUserName(newUser.name)
                userPreferences.setLoggedIn(true)

                _uiState.update { it.copy(isLoading = false) }
                onSuccess()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al registrar usuario: ${e.message}"
                    )
                }
            }
        }
    }

    private fun validateFields(): Boolean {
        val state = _uiState.value
        var isValid = true

        // Validar nombre
        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameError = "El nombre es requerido") }
            isValid = false
        }

        // Validar email
        if (state.email.isBlank()) {
            _uiState.update { it.copy(emailError = "El correo es requerido") }
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            _uiState.update { it.copy(emailError = "Correo inválido") }
            isValid = false
        }

        // Validar contraseña
        if (state.password.isBlank()) {
            _uiState.update { it.copy(passwordError = "La contraseña es requerida") }
            isValid = false
        } else if (state.password.length < 6) {
            _uiState.update { it.copy(passwordError = "Mínimo 6 caracteres") }
            isValid = false
        }

        // Validar confirmación de contraseña
        if (state.confirmPassword.isBlank()) {
            _uiState.update { it.copy(confirmPasswordError = "Confirma tu contraseña") }
            isValid = false
        } else if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(confirmPasswordError = "Las contraseñas no coinciden") }
            isValid = false
        }

        return isValid
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
