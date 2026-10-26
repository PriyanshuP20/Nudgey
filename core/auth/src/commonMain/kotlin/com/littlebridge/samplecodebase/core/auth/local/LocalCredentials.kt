package com.littlebridge.samplecodebase.core.auth.local

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A locally stored on-device credential (single account). */
@Serializable
data class LocalCredentials(
    val email: String,
    val displayName: String? = null,
    val salt: String,
    val passwordHash: String,
)

/** Persists the on-device credential. Implementations live per platform (DI). */
interface LocalCredentialsStore {
    suspend fun load(): LocalCredentials?
    suspend fun save(credentials: LocalCredentials)
    suspend fun clear()
}

/** JSON codec so platform stores only deal with strings. */
object LocalCredentialsCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(value: LocalCredentials): String =
        json.encodeToString(LocalCredentials.serializer(), value)

    fun decode(raw: String): LocalCredentials? =
        runCatching { json.decodeFromString(LocalCredentials.serializer(), raw) }.getOrNull()
}
