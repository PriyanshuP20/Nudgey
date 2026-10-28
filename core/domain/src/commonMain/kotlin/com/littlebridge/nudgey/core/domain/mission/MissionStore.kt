package com.littlebridge.nudgey.core.domain.mission

/** Small persisted key-value seam for mission claims and rewards. */
interface MissionStore {
    suspend fun read(key: String): String?
    suspend fun write(key: String, value: String)
    suspend fun entries(prefix: String): Map<String, String>
}
