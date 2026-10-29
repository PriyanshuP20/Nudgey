package com.littlebridge.nudgey.core.domain.backup

/**
 * Local-first data ownership seam. Export is a portable JSON document; delete
 * removes Nudgey's local wellbeing data, including preferences and history.
 */
interface UserDataManager {
    suspend fun exportJson(): String
    suspend fun deleteAll()
}
