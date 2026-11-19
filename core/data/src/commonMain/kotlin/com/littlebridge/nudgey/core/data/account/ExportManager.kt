package com.littlebridge.nudgey.core.data.account

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Parity-by-composition export: device-only SQLDelight data plus the server's
 * export artifact, wrapped in one JSON document.
 */
class ExportManager(
    private val api: NudgeyApi,
    private val userData: UserDataManager,
    private val store: SyncStore,
    private val dispatchers: AppDispatchers,
) {
    suspend fun combinedExport(): String = withContext(dispatchers.io) {
        val local = runCatching { userData.exportJson() }.getOrElse { "{}" }
        val server = runCatching { serverExport() }.getOrNull()
        buildString {
            append("{\"device\":")
            append(local)
            if (server != null) {
                append(",\"server\":")
                append(server)
            }
            append("}")
        }
    }

    private suspend fun serverExport(): String {
        val key = store.state(SyncStore.KEY_EXPORT_IDEMPOTENCY)
            ?.takeIf { it.isNotBlank() }
            ?: SyncStore.randomUuid().also {
                store.putState(SyncStore.KEY_EXPORT_IDEMPOTENCY, it)
            }
        val jobId = api.export(key).jobId
        var status = "queued"
        repeat(20) {
            val result = api.exportStatus(jobId)
            status = result.status
            if (status == "done") {
                val body = api.downloadExport(jobId)
                store.putState(SyncStore.KEY_EXPORT_IDEMPOTENCY, "")
                return body
            }
            if (status == "failed" || status == "expired") {
                store.putState(SyncStore.KEY_EXPORT_IDEMPOTENCY, "")
                error("Export $status")
            }
            delay(2_000)
        }
        error("Export timed out ($status)")
    }
}
