package com.littlebridge.samplecodebase.core.auth.model

/** Observable authentication state. The app root renders based on this. */
sealed interface AuthState {
    /** Restoring a persisted session (app start). */
    data object Unknown : AuthState

    data object Unauthenticated : AuthState

    data class Authenticated(val session: AuthSession) : AuthState
}
