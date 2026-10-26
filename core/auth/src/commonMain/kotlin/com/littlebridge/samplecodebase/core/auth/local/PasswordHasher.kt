package com.littlebridge.samplecodebase.core.auth.local

import kotlin.random.Random
import okio.ByteString.Companion.encodeUtf8

/**
 * Salted hashing for the on-device account. Common (multiplatform) via Okio.
 *
 * Demo-grade: for production, use a slow KDF (PBKDF2/scrypt/Argon2) and store the
 * verifier in Keystore/Keychain rather than prefs.
 */
interface PasswordHasher {
    fun createSalt(): String
    fun hash(value: String, salt: String): String
}

object Sha256PasswordHasher : PasswordHasher {
    override fun createSalt(): String = buildString {
        repeat(SALT_LENGTH) { append(HEX_CHARS[Random.nextInt(HEX_CHARS.length)]) }
    }

    override fun hash(value: String, salt: String): String =
        "$salt:$value".encodeUtf8().sha256().hex()

    private const val SALT_LENGTH = 32
    private const val HEX_CHARS = "0123456789abcdef"
}
