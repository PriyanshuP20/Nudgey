package com.littlebridge.nudgey.core.auth.session

/**
 * Encrypts a serialized auth payload and transparently reads legacy plaintext
 * values so existing installs migrate on the next session save.
 */
class EncryptedPayloadCodec<T>(
    private val cipher: StringCipher,
    private val encode: (T) -> String,
    private val decode: (String) -> T?,
) {
    fun seal(value: T): String = cipher.encrypt(encode(value))

    fun open(stored: String): T? {
        val plaintext = runCatching { cipher.decrypt(stored) }.getOrNull()
        return decode(plaintext ?: stored)
    }

    fun isEncrypted(stored: String): Boolean = stored.startsWith(PREFIX)

    companion object {
        const val PREFIX = "v1:"
    }
}
