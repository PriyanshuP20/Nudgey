package com.littlebridge.nudgey.core.auth.local

import kotlin.random.Random
import okio.ByteString.Companion.encodeUtf8

/**
 * Salted hashing for the on-device account.
 *
 * Implementations must prefer a slow KDF. [verify] and [needsUpgrade] default to
 * plain hash equality and no migration so test doubles stay simple.
 */
interface PasswordHasher {
    fun createSalt(): String
    fun hash(value: String, salt: String): String

    fun verify(value: String, salt: String, storedHash: String): Boolean =
        hash(value, salt) == storedHash

    /** True when the stored verifier uses a legacy algorithm and should be rehashed. */
    fun needsUpgrade(storedHash: String): Boolean = false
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
