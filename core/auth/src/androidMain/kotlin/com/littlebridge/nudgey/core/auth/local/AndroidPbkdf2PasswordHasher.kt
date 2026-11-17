package com.littlebridge.nudgey.core.auth.local

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import okio.ByteString.Companion.encodeUtf8

/**
 * PBKDF2-HMAC-SHA256 password hasher for the Android on-device account mode.
 *
 * Legacy SHA-256 verifiers are still accepted once, then transparently upgraded
 * by [LocalAuthProvider] on the next successful sign-in.
 */
class AndroidPbkdf2PasswordHasher(
    private val iterations: Int = DEFAULT_ITERATIONS,
    private val saltBytes: Int = SALT_BYTES,
    private val keyLengthBits: Int = KEY_LENGTH_BITS,
) : PasswordHasher {

    init {
        require(iterations >= 10_000) { "iterations must be at least 10,000" }
        require(saltBytes >= 16) { "salt must be at least 16 bytes" }
        require(keyLengthBits >= 256) { "key must be at least 256 bits" }
    }

    private val random = SecureRandom()

    override fun createSalt(): String {
        val bytes = ByteArray(saltBytes)
        random.nextBytes(bytes)
        return Base64.getEncoder().withoutPadding().encodeToString(bytes)
    }

    override fun hash(value: String, salt: String): String {
        val spec = PBEKeySpec(
            value.toCharArray(),
            Base64.getDecoder().decode(salt),
            iterations,
            keyLengthBits,
        )
        return try {
            val derived = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
            "$PREFIX$SEPARATOR$iterations$SEPARATOR${Base64.getEncoder().withoutPadding().encodeToString(derived)}"
        } finally {
            spec.clearPassword()
        }
    }

    override fun verify(value: String, salt: String, storedHash: String): Boolean {
        if (storedHash.startsWith("$PREFIX$SEPARATOR")) {
            return MessageDigest.isEqual(
                hash(value, salt).encodeToByteArray(),
                storedHash.encodeToByteArray(),
            )
        }
        // One-time legacy fallback: the original Salted SHA-256 verifier.
        val legacy = "$salt:$value".encodeUtf8().sha256().hex()
        return MessageDigest.isEqual(
            legacy.encodeToByteArray(),
            storedHash.encodeToByteArray(),
        )
    }

    override fun needsUpgrade(storedHash: String): Boolean =
        !storedHash.startsWith("$PREFIX$SEPARATOR")

    private companion object {
        const val PREFIX = "pbkdf2-sha256"
        const val SEPARATOR = "$"
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val DEFAULT_ITERATIONS = 120_000
        const val SALT_BYTES = 16
        const val KEY_LENGTH_BITS = 256
    }
}
