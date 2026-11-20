package com.littlebridge.nudgey.api

import com.littlebridge.nudgey.api.account.AccountService
import com.littlebridge.nudgey.api.admin.AdminConfigService
import com.littlebridge.nudgey.api.admin.AdminRoleService
import com.littlebridge.nudgey.api.admin.ClientPolicyService
import com.littlebridge.nudgey.api.auth.AuthService
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.content.ContentService
import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.http.RateLimiter
import com.littlebridge.nudgey.api.http.MetricsRegistry
import com.littlebridge.nudgey.api.http.apiJson
import com.littlebridge.nudgey.api.idempotency.IdempotencyService
import com.littlebridge.nudgey.api.lifecycle.DeletionService
import com.littlebridge.nudgey.api.lifecycle.ExportService
import com.littlebridge.nudgey.api.jobs.MaintenanceService
import com.littlebridge.nudgey.api.lifecycle.SupabaseStorage
import com.littlebridge.nudgey.api.notifications.NotificationService
import com.littlebridge.nudgey.api.notifications.PushSender
import com.littlebridge.nudgey.api.missions.MissionService
import com.littlebridge.nudgey.api.progress.ProgressService
import com.littlebridge.nudgey.api.sync.SyncService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AppServices(val config: AppConfig) : AutoCloseable {
    val database = Database(config)
    val auth = AuthService(config)
    val metrics = MetricsRegistry()
    val account = AccountService(database)
    val mission = MissionService(database)
    val content = ContentService(database, apiJson)
    private val pushSender = PushSender(config)
    val clientPolicy = ClientPolicyService(database, apiJson)
    val adminRoles = AdminRoleService(database)
    val adminConfig = AdminConfigService(database, apiJson) { revision ->
        clientPolicy.invalidate()
        val data = mapOf("type" to "config_changed", "revision" to revision.toString())
        listOf("announcements", "config").forEach { topic ->
            runCatching { pushSender.sendData(topic, data) }
        }
    }
    val sync = SyncService(database, apiJson, missionService = mission)
    val progress = ProgressService(database)
    val idempotency = IdempotencyService(database, apiJson)
    val rateLimiter = RateLimiter()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val storage = SupabaseStorage(config)
    val notifications = NotificationService(database, pushSender, apiJson)
    val maintenance = MaintenanceService(database, storage)
    val export = ExportService(database, config, apiJson, scope, storage = storage)
    val deletion = DeletionService(database, auth, scope, storage = storage)

    init {
        // Durable jobs retry on a bounded backoff without an external scheduler.
        scope.launch {
            while (isActive) {
                delay(RETRY_SWEEP_INTERVAL_MILLIS)
                runCatching { export.resumeQueued() }
                runCatching { deletion.resumePending() }
            }
        }
    }

    fun resumeDurableJobs() {
        export.resumeQueued()
        deletion.resumePending()
    }

    override fun close() {
        scope.cancel()
        database.close()
    }

    private companion object {
        const val RETRY_SWEEP_INTERVAL_MILLIS = 60_000L
    }
}
