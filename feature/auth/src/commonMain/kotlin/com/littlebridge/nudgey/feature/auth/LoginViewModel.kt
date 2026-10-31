package com.littlebridge.nudgey.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginAction { EMAIL, GOOGLE, GUEST }

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val action: LoginAction? = null,
    val error: AppError? = null,
    val onDevice: Boolean = false,
) {
    val isLoading: Boolean get() = action != null
}

class LoginViewModel(
    private val authRepository: AuthRepository,
    authMode: AuthMode,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState(onDevice = authMode == AuthMode.ON_DEVICE))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = AuthError.Validation) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.EMAIL, error = null) }
            var result = authRepository.signIn(state.email.trim(), state.password)
            // The design's "Continue" both signs in and creates the account.
            // Firebase may report a missing account as InvalidCredentials when
            // email-enumeration protection is enabled, so try creating the
            // account and treat an existing-email collision as a wrong password.
            if (
                result is ApiState.Error &&
                (result.error == AuthError.UserNotFound || result.error == AuthError.InvalidCredentials)
            ) {
                result = when (val signUp = authRepository.signUp("", state.email.trim(), state.password)) {
                    is ApiState.Error -> if (signUp.error == AuthError.EmailInUse) {
                        ApiState.Error(AuthError.InvalidCredentials)
                    } else {
                        signUp
                    }
                    else -> signUp
                }
            }
            finish(result)
        }
    }

    fun continueAsGuest() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.GUEST, error = null) }
            finish(authRepository.signInAsGuest())
        }
    }

    fun signInWithGoogle(idToken: String) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.GOOGLE, error = null) }
            finish(authRepository.signInWithGoogle(idToken))
        }
    }

    fun onGoogleError() {
        _uiState.update { it.copy(error = AuthError.Unknown()) }
    }

    private fun finish(result: ApiState<*>) {
        _uiState.update {
            when (result) {
                is ApiState.Success -> it.copy(action = null, error = null)
                is ApiState.Error -> it.copy(action = null, error = result.error)
                ApiState.Idle, ApiState.Loading -> it
            }
        }
    }
}
