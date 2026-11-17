package com.littlebridge.nudgey.core.auth.session

/** Symmetric cipher used to protect small auth payloads at rest. */
interface StringCipher {
    fun encrypt(plaintext: String): String

    /** Throws when the value is not an encrypted payload or the key is unavailable. */
    fun decrypt(ciphertext: String): String
}
