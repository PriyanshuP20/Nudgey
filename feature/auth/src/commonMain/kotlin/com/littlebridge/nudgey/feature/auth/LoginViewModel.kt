package com.littlebridge.nudgey.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.AppError
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginAction { EMAIL, GOOGLE, GUEST }

data class LoginUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val action: LoginAction? = null,
    val error: AppError? = null,
    val onDevice: Boolean = false,
    val completed: Boolean = false,
    val linkCollision: Boolean = false,
    val guestProgress: LocalProgressSummary? = null,
) {
    val isLoading: Boolean get() = action != null
}

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val userDataManager: UserDataManager,
    authMode: AuthMode,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState(onDevice = authMode == AuthMode.ON_DEVICE))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { userDataManager.progressSummary() }
                .getOrNull()
                ?.let { summary ->
                    _uiState.update { it.copy(guestProgress = summary) }
                }
        }
    }

    fun onNameChange(value: String) = _uiState.update {
        it.copy(name = value, error = null, linkCollision = false)
    }

    fun onEmailChange(value: String) = _uiState.update {
        it.copy(email = value, error = null, linkCollision = false)
    }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, error = null, linkCollision = false)
    }

    fun submit(signUp: Boolean = false) {
        val state = _uiState.value
        if (!validate(state, requireName = signUp)) return
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.EMAIL, error = null) }
            if (signUp) {
                finish(authRepository.signUp(state.name.trim(), state.email.trim(), state.password))
                return@launch
            }
            var result = authRepository.signIn(state.email.trim(), state.password)
            // The design's "Continue" both signs in and creates the account.
            // Firebase may report a missing account as InvalidCredentials when
            // email-enumeration protection is enabled, so try creating the
            // account and treat an existing-email collision as a wrong password.
            if (
                result is ApiState.Error &&
                (result.error == AuthError.UserNotFound || result.error == AuthError.InvalidCredentials)
            ) {
                val fallbackName = state.name.trim().ifBlank { state.email.substringBefore('@') }
                result = when (val signUp = authRepository.signUp(fallbackName, state.email.trim(), state.password)) {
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

    /** Guest upgrade: link a new email credential without changing the UID. */
    fun createLinkedAccount() {
        val state = _uiState.value
        if (!validate(state, requireName = true)) return
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.EMAIL, error = null, linkCollision = false) }
            finish(
                authRepository.linkWithEmail(
                    state.name.trim(),
                    state.email.trim(),
                    state.password,
                ),
                collisionOnEmailInUse = true,
            )
        }
    }

    /** Guest upgrade: explicitly sign in to an existing account after choosing progress policy. */
    fun signInExisting(guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD) {
        val state = _uiState.value
        if (!validate(state)) return
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.EMAIL, error = null, linkCollision = false) }
            finish(
                authRepository.signIn(
                    state.email.trim(),
                    state.password,
                    guestProgressPolicy,
                ),
            )
        }
    }

    fun linkWithGoogle(idToken: String) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(action = LoginAction.GOOGLE, error = null, linkCollision = false)
            }
            finish(
                authRepository.linkWithGoogle(idToken),
                collisionOnEmailInUse = true,
            )
        }
    }

    fun continueAsGuest() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.GUEST, error = null) }
            finish(authRepository.signInAsGuest())
        }
    }

    fun signInWithGoogle(
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD,
    ) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.GOOGLE, error = null) }
            finish(authRepository.signInWithGoogle(idToken, guestProgressPolicy))
        }
    }

    fun onGoogleError() {
        _uiState.update { it.copy(error = AuthError.Unknown()) }
    }

    fun clearLinkCollision() {
        _uiState.update { it.copy(linkCollision = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetCompletion() {
        _uiState.update { it.copy(completed = false, linkCollision = false) }
    }

    private fun validate(state: LoginUiState, requireName: Boolean = false): Boolean {
        if (state.isLoading) return false
        if (
            (requireName && state.name.isBlank()) ||
            state.email.isBlank() ||
            state.password.isBlank()
        ) {
            _uiState.update { it.copy(error = AuthError.Validation) }
            return false
        }
        return true
    }

    private fun finish(result: ApiState<*>, collisionOnEmailInUse: Boolean = false) {
        _uiState.update {
            when (result) {
                is ApiState.Success -> it.copy(
                    action = null,
                    error = null,
                    completed = true,
                    linkCollision = false,
                )
                is ApiState.Error -> it.copy(
                    action = null,
                    error = result.error,
                    linkCollision = collisionOnEmailInUse && result.error == AuthError.EmailInUse,
                )
                ApiState.Idle, ApiState.Loading -> it
            }
        }
    }
}
