package com.littlebridge.nudgey.core.auth.local

import android.content.Context
import com.littlebridge.nudgey.core.auth.session.AndroidKeystoreStringCipher
import com.littlebridge.nudgey.core.auth.session.EncryptedPayloadCodec
import com.littlebridge.nudgey.core.auth.session.StringCipher

/** Android on-device credential store, encrypted with an Android Keystore key. */
class SharedPreferencesLocalCredentialsStore(
    context: Context,
    cipher: StringCipher = AndroidKeystoreStringCipher(),
) : LocalCredentialsStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val codec = EncryptedPayloadCodec(
        cipher = cipher,
        encode = LocalCredentialsCodec::encode,
        decode = LocalCredentialsCodec::decode,
    )

    override suspend fun load(): LocalCredentials? {
        val stored = prefs.getString(KEY_CREDENTIALS, null) ?: return null
        val credentials = codec.open(stored)
        if (credentials == null) {
            prefs.edit().remove(KEY_CREDENTIALS).apply()
            return null
        }
        if (!codec.isEncrypted(stored)) {
            prefs.edit().putString(KEY_CREDENTIALS, codec.seal(credentials)).apply()
        }
        return credentials
    }

    override suspend fun save(credentials: LocalCredentials) {
        prefs.edit().putString(KEY_CREDENTIALS, codec.seal(credentials)).apply()
    }

    override suspend fun clear() {
        prefs.edit().remove(KEY_CREDENTIALS).apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_local_auth"
        const val KEY_CREDENTIALS = "credentials"
    }
}
