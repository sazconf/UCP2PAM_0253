// [MVVM-VIEWMODEL] Holds RegisterScreen state, validates fields locally, and submits new account to backend.
// KEYWORDS: mvvm, viewmodel, stateflow, register, validation, coroutine, field-errors
package com.example.ternakku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AppResult
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.domain.validation.InputValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRegistered: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null)
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun submitRegister() {
        val current = _uiState.value
        if (current.isLoading) return

        val usernameErr = InputValidators.validateUsername(current.username)
        val emailErr = InputValidators.validateEmail(current.email)
        val passwordErr = InputValidators.validateRegisterPassword(current.password)
        val confirmErr = InputValidators.validateConfirmPassword(
            current.password,
            current.confirmPassword
        )

        if (usernameErr != null || emailErr != null || passwordErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    usernameError = usernameErr,
                    emailError = emailErr,
                    passwordError = passwordErr,
                    confirmPasswordError = confirmErr,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.register(current.username, current.email, current.password)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            usernameError = result.fieldErrors["username"] ?: it.usernameError,
                            emailError = result.fieldErrors["email"] ?: it.emailError,
                            passwordError = result.fieldErrors["password"] ?: it.passwordError,
                            errorMessage = if (result.fieldErrors.isEmpty()) result.message else null
                        )
                    }
                }
            }
        }
    }

    fun consumeRegisteredEvent() {
        _uiState.update { it.copy(isRegistered = false) }
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RegisterViewModel(authRepository) as T
                }
            }
    }
}
