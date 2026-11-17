package com.littlebridge.nudgey.core.auth

import com.littlebridge.nudgey.core.auth.local.AndroidPbkdf2PasswordHasher
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import okio.ByteString.Companion.encodeUtf8

class AndroidPbkdf2PasswordHasherTest {

    private val hasher = AndroidPbkdf2PasswordHasher(iterations = 10_000)

    @Test
    fun `hash verifies and salts are unique`() {
        val salt = hasher.createSalt()
        val hash = hasher.hash("correct horse battery staple", salt)

        assertTrue(hash.startsWith("pbkdf2-sha256$10000$"))
        assertTrue(hasher.verify("correct horse battery staple", salt, hash))
        assertFalse(hasher.verify("wrong password", salt, hash))
        assertFalse(hasher.needsUpgrade(hash))
        assertNotEquals(salt, hasher.createSalt())
    }

    @Test
    fun `legacy SHA-256 verifier is accepted once and flagged for upgrade`() {
        val salt = "0123456789abcdef0123456789abcdef"
        val legacy = "$salt:password".encodeUtf8().sha256().hex()

        assertTrue(hasher.verify("password", salt, legacy))
        assertFalse(hasher.verify("not-the-password", salt, legacy))
        assertTrue(hasher.needsUpgrade(legacy))
    }
}
