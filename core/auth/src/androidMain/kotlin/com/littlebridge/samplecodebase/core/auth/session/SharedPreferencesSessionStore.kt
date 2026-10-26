package com.littlebridge.samplecodebase.core.auth.session

import android.content.Context
import com.littlebridge.samplecodebase.core.auth.model.AuthSession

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
        prefs.edit().putString(KEY_SESSION, AuthSessionCodec.encode(session)).apply()
    }

    override suspend fun clear() {
        prefs.edit().remove(KEY_SESSION).apply()
    }

    private companion object {
        const val PREFS_NAME = "samplecodebase_auth"
        const val KEY_SESSION = "session"
    }
}
