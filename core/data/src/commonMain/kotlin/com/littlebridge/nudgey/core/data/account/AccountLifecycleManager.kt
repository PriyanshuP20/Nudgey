package com.littlebridge.nudgey.core.data.account

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.TokenProvider
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Durable account lifecycle operations: starts the server deletion job, waits
 * for it to finish, then removes local data and the stored session.
 */
class AccountLifecycleManager(
    private val api: NudgeyApi,
    private val userData: UserDataManager,
    private val store: SyncStore,
    private val tokenProvider: TokenProvider,
    private val dispatchers: AppDispatchers,
) {
    suspend fun deleteAccount(reason: String): Result<Unit> = withContext(dispatchers.io) {
        runCatching {
            val started = api.deleteAccount(reason)
            var status = "pending"
            repeat(30) {
                status = api.deletionStatus(started.jobId, started.statusToken).status
                if (status == "done") {
                    userData.deleteAll()
                    store.clear()
                    tokenProvider.onAuthenticationLost()
                    return@runCatching
                }
                if (status == "failed") error("Account deletion failed")
                delay(2_000)
            }
            error("Account deletion timed out ($status)")
        }
    }
}
