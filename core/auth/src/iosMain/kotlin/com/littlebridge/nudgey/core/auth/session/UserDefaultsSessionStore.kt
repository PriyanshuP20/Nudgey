package com.littlebridge.nudgey.core.auth.session

import com.littlebridge.nudgey.core.auth.model.AuthSession
import platform.Foundation.NSUserDefaults

/** iOS session store backed by NSUserDefaults. */
class UserDefaultsSessionStore : SessionStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override suspend fun load(): AuthSession? =
        defaults.stringForKey(KEY_SESSION)?.let(AuthSessionCodec::decode)

    override suspend fun save(session: AuthSession) {
        defaults.setObject(AuthSessionCodec.encode(session), KEY_SESSION)
        defaults.removeObjectForKey(KEY_SIGNED_OUT)
    }

    override suspend fun clear() {
        defaults.removeObjectForKey(KEY_SESSION)
    }

    override suspend fun markSignedOut() {
        defaults.setBool(true, KEY_SIGNED_OUT)
        defaults.removeObjectForKey(KEY_SESSION)
    }

    override suspend fun isSignedOut(): Boolean = defaults.boolForKey(KEY_SIGNED_OUT)

    private companion object {
        const val KEY_SESSION = "nudgey_auth_session"
        const val KEY_SIGNED_OUT = "nudgey_auth_signed_out"
    }
}
