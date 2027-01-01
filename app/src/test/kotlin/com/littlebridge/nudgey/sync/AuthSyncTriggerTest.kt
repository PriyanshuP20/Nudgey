package com.littlebridge.nudgey.sync

import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.AuthUser
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSyncTriggerTest {

    @Test
    fun `sign in and guest upgrade trigger sync`() {
        val guest = authenticated("guest-1", isGuest = true)
        val real = authenticated("real-1")
        assertTrue(shouldRequestSyncOnAuthChange(AuthState.Unauthenticated, real))
        assertTrue(shouldRequestSyncOnAuthChange(guest, real))
        assertTrue(shouldRequestSyncOnAuthChange(real, guest))
    }

    @Test
    fun `cold start token refresh and sign out stay quiet`() {
        val user = authenticated("user-1")
        assertFalse(shouldRequestSyncOnAuthChange(null, user))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unknown, user))
        assertFalse(shouldRequestSyncOnAuthChange(authenticated("user-1"), authenticated("user-1")))
        assertFalse(shouldRequestSyncOnAuthChange(user, AuthState.Unauthenticated))
        assertFalse(shouldRequestSyncOnAuthChange(user, AuthState.Unknown))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unauthenticated, AuthState.Unauthenticated))
    }

    private fun authenticated(id: String, isGuest: Boolean = false): AuthState.Authenticated =
        AuthState.Authenticated(
            AuthSession(
                user = AuthUser(id = id, email = "$id@example.com", isGuest = isGuest),
                accessToken = "token-$id",
            ),
        )
}
