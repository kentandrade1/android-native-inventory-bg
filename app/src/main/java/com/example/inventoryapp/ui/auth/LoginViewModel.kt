package com.example.inventoryapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventoryapp.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,

    val emailError: String? = null,
    val passwordError: String? = null,

    val success: Boolean = false,
    val checkingSession: Boolean = true
)

class LoginViewModel(
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state

    init {
        // auto-login
        viewModelScope.launch {
            val ok = repo.restoreSession()
            _state.value = _state.value.copy(
                checkingSession = false,
                success = ok
            )
        }
    }

    fun setEmail(v: String) {
        _state.value = _state.value.copy(email = v, emailError = null, error = null)
    }

    fun setPassword(v: String) {
        _state.value = _state.value.copy(password = v, passwordError = null, error = null)
    }

    private fun isValidEmail(email: String): Boolean {
        val e = email.trim()
        return e.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))
    }

    fun submit() {
        val email = state.value.email.trim()
        val pass = state.value.password

        var emailErr: String? = null
        var passErr: String? = null

        if (email.isBlank()) emailErr = "Email es requerido"
        else if (!isValidEmail(email)) emailErr = "Email inválido"

        if (pass.isBlank()) passErr = "Password es requerido"
        else if (pass.length < 6) passErr = "Mínimo 6 caracteres"

        if (emailErr != null || passErr != null) {
            _state.value = _state.value.copy(emailError = emailErr, passwordError = passErr)
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)

            val result = repo.login(email, pass)

            _state.value = if (result.isSuccess) {
                _state.value.copy(loading = false, success = true)
            } else {
                _state.value.copy(
                    loading = false,
                    error = result.exceptionOrNull()?.message ?: "Error"
                )
            }
        }
    }
}
