package com.littlebridge.nudgey.core.auth.session

import android.content.Context
import com.littlebridge.nudgey.core.auth.model.AuthSession

/**
 * Android session store backed by SharedPreferences.
 *
 * For production, upgrade to EncryptedSharedPreferences / DataStore with Keystore
 * — the [SessionStore] contract and callers stay unchanged.
 */
class SharedPreferencesSessionStore(
    context: Context,
) : SessionStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun load(): AuthSession? =
        prefs.getString(KEY_SESSION, null)?.let(AuthSessionCodec::decode)

    override suspend fun save(session: AuthSession) {
        prefs.edit()
            .putString(KEY_SESSION, AuthSessionCodec.encode(session))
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
