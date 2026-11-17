package com.littlebridge.nudgey.core.auth.session

import android.content.Context
import com.littlebridge.nudgey.core.auth.model.AuthSession

/**
 * Android session store. Payloads are encrypted with an Android Keystore
 * AES-GCM key; legacy plaintext values are migrated on first read.
 */
class SharedPreferencesSessionStore(
    context: Context,
    cipher: StringCipher = AndroidKeystoreStringCipher(),
) : SessionStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val codec = EncryptedPayloadCodec(
        cipher = cipher,
        encode = AuthSessionCodec::encode,
        decode = AuthSessionCodec::decode,
    )

    override suspend fun load(): AuthSession? {
        val stored = prefs.getString(KEY_SESSION, null) ?: return null
        val session = codec.open(stored)
        if (session == null) {
            // Undecryptable or corrupt: never keep a payload we cannot read.
            prefs.edit().remove(KEY_SESSION).apply()
            return null
        }
        if (!codec.isEncrypted(stored)) {
            // One-time migration from the pre-encryption format.
            prefs.edit().putString(KEY_SESSION, codec.seal(session)).apply()
        }
        return session
    }

    override suspend fun save(session: AuthSession) {
        prefs.edit()
            .putString(KEY_SESSION, codec.seal(session))
            .remove(KEY_SIGNED_OUT)
            .apply()
    }

    override suspend fun clear() {
        prefs.edit().remove(KEY_SESSION).apply()
    }

    override suspend fun markSignedOut() {
        prefs.edit().putBoolean(KEY_SIGNED_OUT, true).remove(KEY_SESSION).apply()
    }

    override suspend fun isSignedOut(): Boolean = prefs.getBoolean(KEY_SIGNED_OUT, false)

    private companion object {
        const val PREFS_NAME = "nudgey_auth"
        const val KEY_SESSION = "session"
        const val KEY_SIGNED_OUT = "signed_out"
    }
}
