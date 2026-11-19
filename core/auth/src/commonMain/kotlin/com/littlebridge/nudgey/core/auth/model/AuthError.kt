package com.littlebridge.nudgey.core.auth.model

import com.littlebridge.nudgey.core.common.AppError

/** Typed auth failures, provider-agnostic. Extends the app-wide error contract. */
sealed interface AuthError : AppError {
    data object Validation : AuthError
    data object InvalidCredentials : AuthError
    data object EmailInUse : AuthError

    /**
     * The email is already attached to an account that uses another provider.
     * [email] is the address from the attempted federated credential when it is
     * known, so the UI can offer a one-time link instead of a dead end.
     */
    data class DifferentSignInMethod(val email: String? = null) : AuthError
    data object WeakPassword : AuthError
    data object UserNotFound : AuthError
    data object SessionExpired : AuthError
    data class Network(val cause: Throwable? = null) : AuthError
    data class Unknown(val cause: Throwable? = null) : AuthError

    override val message: String
        get() = when (this) {
            Validation -> "Email and password are required"
            InvalidCredentials -> "Invalid email or password"
            EmailInUse -> "An account with this email already exists"
            is DifferentSignInMethod -> "This email uses a different sign-in method"
            WeakPassword -> "Password is too weak"
            UserNotFound -> "Account not found"
            SessionExpired -> "Session expired, please sign in again"
            is Network -> cause?.message ?: "Network error"
            is Unknown -> cause?.message ?: "Something went wrong"
        }
}
