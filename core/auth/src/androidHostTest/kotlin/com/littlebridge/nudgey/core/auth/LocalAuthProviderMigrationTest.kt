package com.littlebridge.nudgey.core.auth

import com.littlebridge.nudgey.core.auth.local.AndroidPbkdf2PasswordHasher
import com.littlebridge.nudgey.core.auth.local.LocalAuthProvider
import com.littlebridge.nudgey.core.auth.local.LocalCredentials
import com.littlebridge.nudgey.core.auth.local.LocalCredentialsStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import okio.ByteString.Companion.encodeUtf8

class LocalAuthProviderMigrationTest {

    @Test
    fun `legacy password is rehashed after a successful sign-in`() = runTest {
        val salt = "0123456789abcdef0123456789abcdef"
        val legacyHash = "$salt:password".encodeUtf8().sha256().hex()
        val store = FakeStore(
            LocalCredentials(
                email = "user@example.com",
                displayName = "User",
                salt = salt,
                passwordHash = legacyHash,
            ),
        )
        val provider = LocalAuthProvider(store, AndroidPbkdf2PasswordHasher(iterations = 10_000))

        val session = provider.signIn("user@example.com", "password")

        val upgraded = assertNotNull(store.saved)
        assertTrue(upgraded.passwordHash.startsWith("pbkdf2-sha256$10000$"))
        assertEquals(legacyHash, store.previous?.passwordHash)
        assertEquals("", session.accessToken)
    }

    private class FakeStore(var current: LocalCredentials?) : LocalCredentialsStore {
        var saved: LocalCredentials? = null
        var previous: LocalCredentials? = current

        override suspend fun load(): LocalCredentials? = current
        override suspend fun save(credentials: LocalCredentials) {
            saved = credentials
            current = credentials
        }

        override suspend fun clear() {
            current = null
        }
    }
}
