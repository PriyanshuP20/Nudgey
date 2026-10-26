package com.littlebridge.samplecodebase.core.auth.local

import platform.Foundation.NSUserDefaults

/** iOS on-device credential store (NSUserDefaults). */
class UserDefaultsLocalCredentialsStore : LocalCredentialsStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override suspend fun load(): LocalCredentials? =
        defaults.stringForKey(KEY_CREDENTIALS)?.let(LocalCredentialsCodec::decode)

    override suspend fun save(credentials: LocalCredentials) {
        defaults.setObject(LocalCredentialsCodec.encode(credentials), KEY_CREDENTIALS)
    }

    override suspend fun clear() {
        defaults.removeObjectForKey(KEY_CREDENTIALS)
    }

    private companion object {
        const val KEY_CREDENTIALS = "samplecodebase_local_credentials"
    }
}
