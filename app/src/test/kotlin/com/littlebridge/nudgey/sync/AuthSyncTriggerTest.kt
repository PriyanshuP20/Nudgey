package com.littlebridge.nudgey.sync

import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.AuthUser
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSyncTriggerTest {

    @Test
    fun `real sign in and account switch trigger sync`() {
        val guest = authenticated("guest-1", isGuest = true)
        val real = authenticated("real-1")
        val other = authenticated("real-2")
        assertTrue(shouldRequestSyncOnAuthChange(AuthState.Unauthenticated, real))
        assertTrue(shouldRequestSyncOnAuthChange(real, other))
        assertTrue(shouldRequestSyncOnAuthChange(guest, real))
    }

    @Test
    fun `guest sessions never trigger sync`() {
        val guest = authenticated("guest-1", isGuest = true)
        val real = authenticated("real-1")
        assertFalse(shouldRequestSyncOnAuthChange(null, guest))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unknown, guest))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unauthenticated, guest))
        assertFalse(shouldRequestSyncOnAuthChange(guest, guest))
        assertFalse(shouldRequestSyncOnAuthChange(real, guest))
        assertFalse(shouldRequestSyncOnAuthChange(null, guest, pendingOperations = 5))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unknown, guest, pendingOperations = 3))
    }

    @Test
    fun `cold start token refresh and sign out stay quiet`() {
        val user = authenticated("user-1")
        assertFalse(shouldRequestSyncOnAuthChange(null, user))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unknown, user))
        assertFalse(
            shouldRequestSyncOnAuthChange(authenticated("user-1"), authenticated("user-1"), pendingOperations = 3),
        )
        assertFalse(shouldRequestSyncOnAuthChange(user, AuthState.Unauthenticated))
        assertFalse(shouldRequestSyncOnAuthChange(user, AuthState.Unknown))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unauthenticated, AuthState.Unauthenticated))
    }

    @Test
    fun `cold start restore flushes persisted pending work`() {
        val user = authenticated("user-1")
        assertTrue(shouldRequestSyncOnAuthChange(null, user, pendingOperations = 1))
        assertTrue(shouldRequestSyncOnAuthChange(AuthState.Unknown, user, pendingOperations = 2))
        assertFalse(shouldRequestSyncOnAuthChange(null, user, pendingOperations = 0))
        assertFalse(shouldRequestSyncOnAuthChange(AuthState.Unknown, user, pendingOperations = 0))
    }

    private fun authenticated(id: String, isGuest: Boolean = false): AuthState.Authenticated =
        AuthState.Authenticated(
            AuthSession(
                user = AuthUser(id = id, email = "$id@example.com", isGuest = isGuest),
                accessToken = "token-$id",
            ),
        )
}
