package com.littlebridge.nudgey.core.data.sync

import com.littlebridge.nudgey.core.domain.sync.ProfileSyncActions
import com.littlebridge.nudgey.core.domain.sync.SyncNowAction

/** Bridges domain-level sync actions to the data-layer implementations. */
class DataSyncActions(
    private val store: SyncStore,
    private val coordinator: SyncCoordinator,
) : ProfileSyncActions, SyncNowAction {
    override suspend fun enqueueProfile(displayName: String, occurredAtEpochMillis: Long) {
        store.enqueueProfile(displayName, occurredAtEpochMillis)
    }

    override fun requestSync() = coordinator.requestSync()

    override suspend fun syncNow(): Boolean = coordinator.syncNow()
}
