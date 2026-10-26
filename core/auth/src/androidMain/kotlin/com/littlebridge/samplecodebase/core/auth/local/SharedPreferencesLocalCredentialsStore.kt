package com.littlebridge.samplecodebase.core.auth.local

import android.content.Context

/** Android on-device credential store (SharedPreferences). */
class SharedPreferencesLocalCredentialsStore(
    context: Context,
) : LocalCredentialsStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun load(): LocalCredentials? =
        prefs.getString(KEY_CREDENTIALS, null)?.let(LocalCredentialsCodec::decode)

    override suspend fun save(credentials: LocalCredentials) {
        prefs.edit().putString(KEY_CREDENTIALS, LocalCredentialsCodec.encode(credentials)).apply()
    }

    override suspend fun clear() {
        prefs.edit().remove(KEY_CREDENTIALS).apply()
    }

    private companion object {
        const val PREFS_NAME = "samplecodebase_local_auth"
        const val KEY_CREDENTIALS = "credentials"
    }
}
