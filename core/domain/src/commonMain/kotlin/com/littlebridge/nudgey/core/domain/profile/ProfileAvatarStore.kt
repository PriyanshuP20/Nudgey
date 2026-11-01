package com.littlebridge.nudgey.core.domain.profile

import kotlinx.coroutines.flow.Flow

/**
 * Device-local profile photos keyed by provider user id. Google accounts also
 * expose a remote photo URL; this store holds optional custom overrides.
 */
interface ProfileAvatarStore {
    fun observe(userId: String): Flow<String?>

    /** Copies the picked image into app storage and returns its local path. */
    suspend fun save(userId: String, uri: String): String?

    suspend fun clear(userId: String)
}
