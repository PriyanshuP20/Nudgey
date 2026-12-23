package com.littlebridge.nudgey.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.AppError
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.validation.ValidationError
import com.littlebridge.nudgey.core.common.validation.ValidationResult
import com.littlebridge.nudgey.core.common.validation.validateDisplayName
import com.littlebridge.nudgey.core.common.validation.validateEmail
import com.littlebridge.nudgey.core.common.validation.validatePassword
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginAction { EMAIL, GOOGLE, GUEST, RESET }

data class LoginUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val action: LoginAction? = null,
    val error: AppError? = null,
    val nameError: ValidationError? = null,
    val emailError: ValidationError? = null,
    val passwordError: ValidationError? = null,
    val onDevice: Boolean = false,
    val completed: Boolean = false,
    val linkCollision: Boolean = false,
    val googleLinkRequired: Boolean = false,
    val googleLinkEmail: String? = null,
    val guestProgress: LocalProgressSummary? = null,
    val resetSent: Boolean = false,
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

    /** Kept across the link prompt so confirming can finish the original Google attempt. */
    private var pendingGoogleToken: String? = null
    private var pendingGooglePolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD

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
        it.copy(name = value, nameError = null, error = null, linkCollision = false)
    }

    fun onEmailChange(value: String) = _uiState.update {
        it.copy(email = value, emailError = null, error = null, linkCollision = false, resetSent = false)
    }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, passwordError = null, error = null, linkCollision = false, resetSent = false)
    }

    /** Sends a password-reset email; the caller stays on the sign-in form. */
    fun requestPasswordReset() {
        val state = _uiState.value
        if (state.isLoading) return
        val emailError = (validateEmail(state.email) as? ValidationResult.Invalid)?.error
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError, resetSent = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(action = LoginAction.RESET, error = null, resetSent = false)
            }
            when (val result = authRepository.sendPasswordReset(state.email.trim())) {
                is ApiState.Success -> _uiState.update {
                    it.copy(action = null, resetSent = true)
                }
                is ApiState.Error -> _uiState.update {
                    it.copy(action = null, error = result.error)
                }
                else -> _uiState.update { it.copy(action = null) }
            }
        }
    }

    fun submit(signUp: Boolean = false) {
        val state = _uiState.value
        val nameError = if (signUp) (validateDisplayName(state.name) as? ValidationResult.Invalid)?.error else null
        val emailError = (validateEmail(state.email) as? ValidationResult.Invalid)?.error
        val passwordError = if (signUp) {
            (validatePassword(state.password) as? ValidationResult.Invalid)?.error
        } else if (state.password.isBlank()) {
            ValidationError.BLANK
        } else {
            null
        }
        if (nameError != null || emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.EMAIL, error = null) }
            if (signUp) {
                finish(authRepository.signUp(state.name.trim(), state.email.trim(), state.password))
                return@launch
            }
            finish(authRepository.signIn(state.email.trim(), state.password))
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
        if (_uiState.value.isLoading && _uiState.value.action != LoginAction.GOOGLE) return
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

    /**
     * Marks the Google sheet as open so the button shows progress and cannot
     * launch a second credential request.
     */
    fun beginGooglePrompt(): Boolean {
        if (_uiState.value.isLoading) return false
        _uiState.update { it.copy(action = LoginAction.GOOGLE, error = null) }
        return true
    }

    fun onGoogleCancelled() {
        if (_uiState.value.action == LoginAction.GOOGLE) {
            _uiState.update { it.copy(action = null) }
        }
    }

    fun signInWithGoogle(
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD,
    ) {
        if (_uiState.value.isLoading && _uiState.value.action != LoginAction.GOOGLE) return
        pendingGoogleToken = idToken
        pendingGooglePolicy = guestProgressPolicy
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    action = LoginAction.GOOGLE,
                    error = null,
                    googleLinkRequired = false,
                )
            }
            val result = authRepository.signInWithGoogle(idToken, guestProgressPolicy)
            val error = (result as? ApiState.Error)?.error
            if (error is AuthError.DifferentSignInMethod) {
                // This email belongs to a password account. Keep the Google
                // token and ask for the password once so the two identities
                // can be linked instead of failing the sign-in.
                val email = error.email?.takeIf { it.isNotBlank() }
                    ?: _uiState.value.email.trim().takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        action = null,
                        error = null,
                        email = email ?: it.email,
                        googleLinkRequired = true,
                        googleLinkEmail = email,
                    )
                }
            } else {
                pendingGoogleToken = null
                finish(result)
            }
        }
    }

    /**
     * Completes the interrupted Google attempt: proves ownership of the
     * existing password account, then links Google to it so either method works
     * on every future sign-in.
     */
    fun connectGoogleToPasswordAccount() {
        val state = _uiState.value
        if (state.isLoading) return
        val token = pendingGoogleToken ?: return
        val email = state.email.trim()
        if (email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = AuthError.Validation) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(action = LoginAction.GOOGLE, error = null) }
            when (
                val result = authRepository.connectGoogle(
                    email = email,
                    password = state.password,
                    idToken = token,
                    guestProgressPolicy = pendingGooglePolicy,
                )
            ) {
                is ApiState.Success -> {
                    pendingGoogleToken = null
                    _uiState.update {
                        it.copy(
                            action = null,
                            error = null,
                            completed = true,
                            googleLinkRequired = false,
                            googleLinkEmail = null,
                            password = "",
                        )
                    }
                }
                is ApiState.Error -> _uiState.update {
                    it.copy(action = null, error = result.error)
                }
                ApiState.Idle, ApiState.Loading -> Unit
            }
        }
    }

    fun cancelGoogleLink() {
        pendingGoogleToken = null
        _uiState.update {
            it.copy(
                googleLinkRequired = false,
                googleLinkEmail = null,
                password = "",
                error = null,
            )
        }
    }

    fun onGoogleError() {
        _uiState.update { it.copy(action = null, error = AuthError.Unknown()) }
    }

    fun clearLinkCollision() {
        _uiState.update { it.copy(linkCollision = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetCompletion() {
        _uiState.update {
            it.copy(
                completed = false,
                linkCollision = false,
                googleLinkRequired = false,
                googleLinkEmail = null,
            )
        }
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
                    googleLinkRequired = false,
                    googleLinkEmail = null,
                )
                is ApiState.Error -> {
                    val collision = collisionOnEmailInUse && (
                        result.error == AuthError.EmailInUse ||
                            result.error is AuthError.DifferentSignInMethod
                    )
                    it.copy(
                        action = null,
                        error = if (collision) null else result.error,
                        linkCollision = collision,
                    )
                }
                ApiState.Idle, ApiState.Loading -> it
            }
        }
    }
}
