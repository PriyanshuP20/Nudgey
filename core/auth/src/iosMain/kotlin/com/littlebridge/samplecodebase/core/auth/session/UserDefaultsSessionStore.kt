package com.littlebridge.samplecodebase.core.auth.session

import com.littlebridge.samplecodebase.core.auth.model.AuthSession
import platform.Foundation.NSUserDefaults

/** iOS session store backed by NSUserDefaults. */
class UserDefaultsSessionStore : SessionStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override suspend fun load(): AuthSession? =
        defaults.stringForKey(KEY_SESSION)?.let(AuthSessionCodec::decode)

    override suspend fun save(session: AuthSession) {
        defaults.setObject(AuthSessionCodec.encode(session), KEY_SESSION)
    }

    override suspend fun clear() {
        defaults.removeObjectForKey(KEY_SESSION)
    }

    private companion object {
        const val KEY_SESSION = "samplecodebase_auth_session"
    }
}
