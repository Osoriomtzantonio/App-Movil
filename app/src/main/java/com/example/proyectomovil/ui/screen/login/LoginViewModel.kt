package com.example.proyectomovil.ui.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomovil.core.util.UserPreferences
import com.example.proyectomovil.data.local.dao.UserDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null) }
    }

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value

            // Validaciones
            if (!validateFields()) {
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Intentar login
                val user = userDao.login(
                    email = state.email.trim().lowercase(),
                    password = state.password
                )

                if (user != null) {
                    // Login exitoso, guardar sesión
                    userPreferences.saveUserId(user.id)
                    userPreferences.saveUserName(user.name)
                    userPreferences.setLoggedIn(true)

                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                } else {
                    // Credenciales incorrectas
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Correo o contraseña incorrectos"
                        )
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al iniciar sesión: ${e.message}"
                    )
                }
            }
        }
    }

    private fun validateFields(): Boolean {
        val state = _uiState.value
        var isValid = true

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
        }

        return isValid
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
