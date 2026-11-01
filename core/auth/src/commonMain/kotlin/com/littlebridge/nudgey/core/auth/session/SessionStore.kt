package com.littlebridge.nudgey.core.auth.session

import com.littlebridge.nudgey.core.auth.model.AuthSession
import kotlinx.serialization.json.Json

/**
 * Persists the active session across app launches. Implementations are provided
 * per platform via DI (SharedPreferences/DataStore on Android, NSUserDefaults/
 * Keychain on iOS) — no expect/actual.
 *
 * For production, back this with encrypted storage (Android Keystore /
 * EncryptedSharedPreferences, iOS Keychain) rather than plain prefs.
 */
interface SessionStore {
    suspend fun load(): AuthSession?
    suspend fun save(session: AuthSession)
    suspend fun clear()

    /** Marks an explicit logout so app restart does not silently create a guest. */
    suspend fun markSignedOut() = Unit

    suspend fun isSignedOut(): Boolean = false
}

/** Serializes [AuthSession] to/from JSON so platform stores only deal with strings. */
object AuthSessionCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(session: AuthSession): String = json.encodeToString(AuthSession.serializer(), session)

    fun decode(raw: String): AuthSession? =
        runCatching { json.decodeFromString(AuthSession.serializer(), raw) }.getOrNull()
}
