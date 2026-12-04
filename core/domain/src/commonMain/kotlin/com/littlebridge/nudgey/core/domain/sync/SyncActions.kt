package com.littlebridge.nudgey.core.domain.sync

/** Feature-facing contract for queueing a profile-name update. */
interface ProfileSyncActions {
    suspend fun enqueueProfile(displayName: String, occurredAtEpochMillis: Long)
    fun requestSync()
}

/** Feature-facing contract for requesting an immediate synchronization. */
interface SyncNowAction {
    suspend fun syncNow(): Boolean
}
