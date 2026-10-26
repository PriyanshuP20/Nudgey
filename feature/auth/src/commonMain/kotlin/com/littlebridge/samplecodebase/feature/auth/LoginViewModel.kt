package com.littlebridge.samplecodebase.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.samplecodebase.core.auth.AuthMode
import com.littlebridge.samplecodebase.core.auth.model.AuthError
import com.littlebridge.samplecodebase.core.auth.repository.AuthRepository
import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.common.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isSignUp: Boolean = false,
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val onDevice: Boolean = false,
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    authMode: AuthMode,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState(onDevice = authMode == AuthMode.ON_DEVICE))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun onDisplayNameChange(value: String) = _uiState.update { it.copy(displayName = value, error = null) }

    fun toggleMode() = _uiState.update {
        it.copy(isSignUp = !it.isSignUp, error = null)
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = AuthError.Validation) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (state.isSignUp) {
                authRepository.signUp(state.displayName, state.email, state.password)
            } else {
                authRepository.signIn(state.email, state.password)
            }
            _uiState.update {
                when (result) {
                    is ApiState.Success -> it.copy(isLoading = false)
                    is ApiState.Error -> it.copy(isLoading = false, error = result.error)
                    ApiState.Idle, ApiState.Loading -> it.copy(isLoading = true)
                }
            }
        }
    }
}
