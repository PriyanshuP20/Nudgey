package com.littlebridge.samplecodebase.core.auth.repository

import com.littlebridge.samplecodebase.core.auth.model.AuthSession
import com.littlebridge.samplecodebase.core.auth.model.AuthState
import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.common.TokenProvider
import kotlinx.coroutines.flow.StateFlow

/**
 * Single entry point for authentication used by the UI. It also implements
 * [TokenProvider] so the network layer can obtain/refresh the access token and
 * trigger auto-logout — without either module depending on the other concretely.
 */
interface AuthRepository : TokenProvider {
    val authState: StateFlow<AuthState>

    /** Loads any persisted session. Call once at app start. */
    suspend fun restore()

    suspend fun signIn(email: String, password: String): ApiState<AuthSession>

    suspend fun signUp(displayName: String, email: String, password: String): ApiState<AuthSession>

    suspend fun signOut()
}
