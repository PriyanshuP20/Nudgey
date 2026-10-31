package com.littlebridge.nudgey.core.data.sync

/** Fire-and-forget trigger used by repositories after they enqueue an outbox op. */
interface SyncScheduler {
    fun requestSync()
}
