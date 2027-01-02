package com.littlebridge.nudgey.api

import com.littlebridge.nudgey.api.account.AccountService
import com.littlebridge.nudgey.api.account.DevicePatchRequest
import com.littlebridge.nudgey.api.account.DeviceRegistrationRequest
import com.littlebridge.nudgey.api.config.ClientPolicyDecision
import com.littlebridge.nudgey.api.idempotency.IdempotencyResult
import com.littlebridge.nudgey.api.missions.MissionRepository
import com.littlebridge.nudgey.api.notifications.NotificationRepository
import com.littlebridge.nudgey.api.auth.AuthPrincipal
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.apiJson
import com.littlebridge.nudgey.api.sync.SyncOperation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import kotlinx.coroutines.delay
import org.flywaydb.core.Flyway
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.Base64
import java.util.UUID
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

class BackendIntegrationTest {
    companion object {
        private lateinit var postgres: EmbeddedPostgres
        private lateinit var services: AppServices
        private lateinit var config: AppConfig

        @JvmStatic
        @BeforeAll
        fun setUp() {
            postgres = EmbeddedPostgres.builder().start()
            val base = AppConfig.fromEnv { null }
            config = base.copy(
                appEnv = "test",
                databaseUrl = postgres.getJdbcUrl("postgres", "postgres"),
                databaseUser = "postgres",
                databasePassword = "postgres",
                databaseMaxPoolSize = 4,
                dbMigrateOnStart = true,
                authDevMode = true,
                internalJobsToken = "test-jobs-token",
                publicBaseUrl = "http://localhost:8080",
            )
            services = AppServices(config)
            services.database.initialize()
        }

        @JvmStatic
        @AfterAll
        fun tearDown() {
            services.close()
            postgres.close()
        }
    }

    @Test
    fun `migrations seed content and core sync flow works`() {
        val principal = AuthPrincipal("user-1", "user1@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)

        val preferences = services.account.preferences(principal).first
        assertEquals(1, preferences.rowVersion)
        assertEquals(25, preferences.preferences.defaultDurationMinutes)

        val now = System.currentTimeMillis()
        val focusPayload = buildJsonObject {
            put("sessionId", UUID.randomUUID().toString())
            put("startedAtEpochMillis", now - 1_500_000)
            put("completedAtEpochMillis", now)
            put("timezone", "UTC")
            put("durationSeconds", 1_500)
            put("breakSeconds", 0)
        }
        val focusOp = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            type = "FOCUS_SESSION_COMPLETED",
            occurredAtEpochMillis = now,
            payload = focusPayload,
        )
        val focusResult = services.sync.push(user.id, listOf(focusOp)).single()
        assertEquals("applied", focusResult.status)

        val duplicate = services.sync.push(user.id, listOf(focusOp)).single()
        assertEquals("duplicate", duplicate.status)

        val page = services.sync.pull(user.id, 0, 50)
        assertTrue(page.data.results.any { it.toString().contains("FOCUS_SESSION") })

        val progress = services.progress.progress(user.id, "UTC")
        assertEquals(1, progress.focus.sessionsToday)
        assertEquals(25, progress.focus.minutesToday)

        val claim = services.mission.claim(user.id, "focus_25", now, "UTC")
        assertEquals("claimed", claim.status)
        assertEquals(50, claim.xpDelta)
        assertEquals(50, services.mission.balance(user.id).xpBalance)

        val prefsPayload = buildJsonObject {
            put(
                "preferences",
                preferences.preferences.copy(defaultDurationMinutes = 30, focusSound = "VIBRATION").toJson(),
            )
            put("baseRowVersion", 1)
        }
        val prefsOp = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            type = "PREFERENCES_UPDATED",
            occurredAtEpochMillis = now,
            payload = prefsPayload,
        )
        val prefsResult = services.sync.push(user.id, listOf(prefsOp)).single()
        assertEquals("applied", prefsResult.status)
        assertEquals(2, prefsResult.rowVersion)
        val savedPreferences = services.account.preferences(principal).first.preferences
        assertEquals(30, savedPreferences.defaultDurationMinutes)
        assertEquals("VIBRATION", savedPreferences.focusSound)

        val stalePayload = buildJsonObject {
            put("preferences", preferences.preferences.copy(defaultDurationMinutes = 40).toJson())
            put("baseRowVersion", 1)
        }
        val staleOp = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            type = "PREFERENCES_UPDATED",
            occurredAtEpochMillis = now,
            payload = stalePayload,
        )
        val staleResult = services.sync.push(user.id, listOf(staleOp)).single()
        assertEquals("rejected", staleResult.status)
        assertTrue(staleResult.retryable)

        val exportJob = services.export.request(user.id)
        var exportStatus = services.export.status(user.id, exportJob)
        var attempts = 0
        while (exportStatus.status == "queued" && attempts < 100) {
            Thread.sleep(50)
            exportStatus = services.export.status(user.id, exportJob)
            attempts++
        }
        assertEquals("done", exportStatus.status)
        assertTrue(services.export.download(user.id, exportJob).contains("focusSessions"))
    }

    @Test
    fun `preference etags match weak and strong forms`() {
        val service = services.account
        val strong = service.etag(7)
        assertEquals("\"pref-7\"", strong)
        assertTrue(service.etagMatches(strong, 7))
        assertTrue(service.etagMatches("W/$strong", 7))
        assertTrue(service.etagMatches("\"other\", W/$strong", 7))
        assertTrue(service.etagMatches("*", 7))
        assertFalse(service.etagMatches(strong, 8))
        assertFalse(service.etagMatches(null, 7))
    }

    @Test
    fun `in-progress idempotency keys are safe to retry`() {
        val principal = AuthPrincipal("idem-user", "idem@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)
        val key = UUID.randomUUID().toString()

        val first = services.idempotency.begin(user.id, key, "export")
        assertTrue(first is IdempotencyResult.Proceed)
        val second = services.idempotency.begin(user.id, key, "export")
        assertTrue(second is IdempotencyResult.InProgress)

        services.idempotency.complete(
            user.id,
            (first as IdempotencyResult.Proceed).key,
            buildJsonObject { put("ok", true) },
        )
        val third = services.idempotency.begin(user.id, key, "export")
        assertTrue(third is IdempotencyResult.Existing)
    }

    @Test
    fun `mission claim insert is conflict safe`() {
        val principal = AuthPrincipal("claim-race-user", "claim-race@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)
        val repository = MissionRepository()

        services.database.transaction { connection ->
            assertTrue(repository.insertClaim(connection, user.id, "focus_25", "race-period", "UTC", 50))
            assertFalse(repository.insertClaim(connection, user.id, "focus_25", "race-period", "UTC", 50))
        }
    }

    @Test
    fun `plan-aware focus and manual missions use the aligned policy`() {
        val principal = AuthPrincipal("mission-policy-user", "mission-policy@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)
        val now = System.currentTimeMillis()
        val sessionId = UUID.randomUUID().toString()

        val push = services.sync.push(
            user.id,
            listOf(
                SyncOperation(
                    operationId = UUID.randomUUID().toString(),
                    type = "FOCUS_SESSION_COMPLETED",
                    occurredAtEpochMillis = now,
                    payload = buildJsonObject {
                        put("sessionId", sessionId)
                        put("startedAtEpochMillis", now - 600_000)
                        put("completedAtEpochMillis", now)
                        put("timezone", "UTC")
                        put("durationSeconds", 600)
                    },
                ),
            ),
        ).single()
        assertEquals("applied", push.status)

        val focusClaim = services.mission.claim(user.id, "focus_25", now, "UTC")
        assertEquals("claimed", focusClaim.status)
        assertEquals(50, focusClaim.xpDelta)

        val manualClaim = services.mission.claim(user.id, "short_break", now, "UTC")
        assertEquals("claimed", manualClaim.status)
        assertEquals(0, manualClaim.xpDelta)
        assertEquals(50, services.mission.balance(user.id).xpBalance)

        val manualReplay = services.mission.claim(user.id, "short_break", now, "UTC")
        assertEquals("already_claimed", manualReplay.status)
        assertEquals(0, manualReplay.xpDelta)
        assertEquals(50, services.mission.balance(user.id).xpBalance)

        val unknown = services.mission.claim(user.id, "does_not_exist", now, "UTC")
        assertEquals("rejected", unknown.status)
        assertEquals("E-MISSION-NOT-ELIGIBLE", unknown.reason)
    }

    @Test
    fun `legacy non-uuid session ids sync and can be tombstoned`() {
        val principal = AuthPrincipal("legacy-ids-user", "legacy@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)

        val now = System.currentTimeMillis()
        val focusId = "${now - 1_500_000}-a1b2c3"
        val activityId = "${now - 600_000}-d4e5f6"
        val focusOp = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            type = "FOCUS_SESSION_COMPLETED",
            occurredAtEpochMillis = now,
            payload = buildJsonObject {
                put("sessionId", focusId)
                put("startedAtEpochMillis", now - 1_500_000)
                put("completedAtEpochMillis", now)
                put("timezone", "UTC")
                put("durationSeconds", 1_500)
            },
        )
        val activityOp = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            type = "ACTIVITY_SESSION_COMPLETED",
            occurredAtEpochMillis = now,
            payload = buildJsonObject {
                put("sessionId", activityId)
                put("activityId", "go-for-a-walk")
                put("startedAtEpochMillis", now - 600_000)
                put("completedAtEpochMillis", now)
                put("timezone", "UTC")
                put("durationSeconds", 600)
            },
        )
        val results = services.sync.push(user.id, listOf(focusOp, activityOp))
        assertEquals(listOf("applied", "applied"), results.map { it.status })

        val page = services.sync.pull(user.id, 0, 50)
        val serialized = page.data.results.joinToString("\n")
        assertContains(serialized, focusId)
        assertContains(serialized, activityId)

        val progress = services.progress.progress(user.id, "UTC")
        assertEquals(1, progress.focus.sessionsToday)
        assertEquals(1, progress.activity.completedToday)

        val tombstone = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            type = "TOMBSTONE",
            occurredAtEpochMillis = now + 1,
            payload = buildJsonObject {
                put("kind", "focus_session")
                put("targetId", focusId)
                put("deletedAtEpochMillis", now + 1)
            },
        )
        val tombstoneResult = services.sync.push(user.id, listOf(tombstone)).single()
        assertEquals("applied", tombstoneResult.status)

        val afterDelete = services.sync.pull(user.id, 0, 50)
        assertTrue(afterDelete.data.tombstones.any { it.targetId == focusId })
        assertEquals(0, services.progress.progress(user.id, "UTC").focus.sessionsToday)

        // A retried rejected operation must return its stored rejection, not fail.
        val invalid = focusOp.copy(
            operationId = UUID.randomUUID().toString(),
            payload = buildJsonObject {
                put("sessionId", "${now}-bad")
                put("startedAtEpochMillis", now - 60_000)
                put("completedAtEpochMillis", now)
                put("timezone", "UTC")
                put("durationSeconds", 999_999)
            },
        )
        assertEquals("rejected", services.sync.push(user.id, listOf(invalid)).single().status)
        val retried = services.sync.push(user.id, listOf(invalid)).single()
        assertEquals("rejected", retried.status)
        assertEquals("E-VALIDATION", retried.reason)
    }

    @Test
    fun `account deletion purges data and closes the gate`() {
        val principal = AuthPrincipal("delete-user", "delete@example.com", true, null, false)
        services.account.resolveActiveUser(principal)

        val started = services.deletion.request(principal, null)
        var status = services.deletion.status(started.jobId, started.statusToken)
        var attempts = 0
        while (status.status != "done" && status.status != "failed" && attempts < 100) {
            Thread.sleep(50)
            status = services.deletion.status(started.jobId, started.statusToken)
            attempts++
        }

        assertEquals("done", status.status)
        try {
            services.account.resolveActiveUser(principal)
            fail("Deleted account should not resolve")
        } catch (e: ApiException) {
            assertEquals(410, e.status.value)
        }
    }

    @Test
    fun `content endpoints serve seeded revisions`() {
        val bootstrap = services.content.bootstrap()
        assertEquals(2, bootstrap.revisions.missions)
        val (missions, _) = services.content.missions()
        assertTrue(missions.items.any { it.toString().contains("focus_25") })
        val weekly = missions.items.first {
            it["id"]?.jsonPrimitive?.content == "weekly_sessions"
        }
        assertEquals("3", weekly["target"]?.jsonPrimitive?.content)
        val manual = missions.items.first {
            it["id"]?.jsonPrimitive?.content == "short_break"
        }
        assertEquals("0", manual["rewardXp"]?.jsonPrimitive?.content)
        val (activities, _) = services.content.activities(category = "MOVE", energy = null, durationBand = null)
        assertTrue(activities.items.isNotEmpty())
    }

    @Test
    fun `http routes authenticate serialize and apply operations`() = testApplication {
        application { module(config) }
        val auth = "Bearer dev:http-user:http@example.com"

        val unauthorized = client.get("/v1/me")
        assertEquals(HttpStatusCode.Unauthorized, unauthorized.status)

        val me = client.get("/v1/me") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, me.status)
        assertContains(me.bodyAsText(), "\"userId\"")

        val prefs = client.get("/v1/me/preferences") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, prefs.status)
        assertContains(prefs.bodyAsText(), "\"rowVersion\"")

        val device = client.post("/v1/devices") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody(
                """{"clientId":"${UUID.randomUUID()}","platform":"android","appVersion":"1.0.0","locale":"en-US","timezone":"UTC"}""",
            )
        }
        assertEquals(HttpStatusCode.OK, device.status)

        val now = System.currentTimeMillis()
        val opId = UUID.randomUUID()
        val push = client.post("/v1/sync/push") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody(
                """{"operations":[{"operationId":"$opId","type":"FOCUS_SESSION_COMPLETED","schemaVersion":1,"occurredAtEpochMillis":$now,"payload":{"sessionId":"${UUID.randomUUID()}","startedAtEpochMillis":${now - 1_500_000},"completedAtEpochMillis":$now,"timezone":"UTC","durationSeconds":1500}}]}""",
            )
        }
        assertEquals(HttpStatusCode.OK, push.status)
        assertContains(push.bodyAsText(), "applied")

        val pull = client.get("/v1/sync/pull?limit=50") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, pull.status)
        assertContains(pull.bodyAsText(), "FOCUS_SESSION")

        val claim = client.post("/v1/missions/focus_25/claim") {
            header("Authorization", auth)
            header("Idempotency-Key", UUID.randomUUID().toString())
            contentType(ContentType.Application.Json)
            setBody("""{"occurredAtEpochMillis":$now,"timezone":"UTC"}""")
        }
        assertEquals(HttpStatusCode.OK, claim.status)
        assertContains(claim.bodyAsText(), "claimed")

        val progress = client.get("/v1/progress?timezone=UTC") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, progress.status)
        assertContains(progress.bodyAsText(), "\"sessionsToday\"")

        val activities = client.get("/v1/content/activities")
        assertEquals(HttpStatusCode.OK, activities.status)
        assertContains(activities.bodyAsText(), "go-for-a-walk")

        val notifications = client.get("/v1/notifications") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, notifications.status)
        assertContains(notifications.bodyAsText(), "category")

        val internalUnauthorized = client.post("/internal/jobs/run") {
            header("Authorization", "Bearer wrong")
        }
        assertEquals(HttpStatusCode.Unauthorized, internalUnauthorized.status)

        val internal = client.post("/internal/jobs/run") {
            header("Authorization", "Bearer test-jobs-token")
        }
        assertEquals(HttpStatusCode.OK, internal.status)
        assertContains(internal.bodyAsText(), "syncOperationsPruned")
    }

    @Test
    fun `notification center and internal jobs are wired`() {
        val principal = AuthPrincipal("notify-user", "notify@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)

        val page = services.notifications.list(user.id, null, 50)
        assertTrue(page.items.isNotEmpty())
        val first = page.items.first()
        val read = services.notifications.markRead(user.id, first.id)
        assertTrue(read.readAtEpochMillis > 0)

        val device = services.account.registerDevice(
            principal,
            DeviceRegistrationRequest(
                clientId = UUID.randomUUID().toString(),
                platform = "android",
                appVersion = "1.0.0",
                locale = "en-US",
                timezone = "UTC",
            ),
        )
        val patched = services.account.patchDevice(
            principal,
            device.clientId,
            DevicePatchRequest(fcmToken = "test-fcm", topics = listOf("announcements")),
        )
        assertEquals(device.clientId, patched.clientId)

        // A reinstall gets a new client id but the same FCM token. The legacy
        // row must collapse instead of leaving another device entry.
        val reinstall = services.account.registerDevice(
            principal,
            DeviceRegistrationRequest(
                clientId = UUID.randomUUID().toString(),
                platform = "android",
                appVersion = "1.0.0",
                locale = "en-US",
                timezone = "UTC",
            ),
        )
        services.account.patchDevice(
            principal,
            reinstall.clientId,
            DevicePatchRequest(fcmToken = "test-fcm"),
        )
        val deviceRows = services.database.transaction { connection ->
            connection.prepareStatement(
                "SELECT COUNT(*) AS rows FROM user_devices WHERE user_id = ?",
            ).bind(user.id).queryOne { it.getInt("rows") } ?: 0
        }
        assertEquals(1, deviceRows)

        // Signing the same installation into another account must release the
        // token from the previous account instead of leaking notifications.
        val otherPrincipal = AuthPrincipal("notify-user-2", "notify2@example.com", true, null, false)
        val otherUser = services.account.resolveActiveUser(otherPrincipal)
        val otherDevice = services.account.registerDevice(
            otherPrincipal,
            DeviceRegistrationRequest(
                clientId = UUID.randomUUID().toString(),
                platform = "android",
                appVersion = "1.0.0",
                locale = "en-US",
                timezone = "UTC",
            ),
        )
        services.account.patchDevice(
            otherPrincipal,
            otherDevice.clientId,
            DevicePatchRequest(fcmToken = "test-fcm"),
        )
        val oldAccountBound = services.database.transaction { connection ->
            connection.prepareStatement(
                "SELECT COUNT(*) AS rows FROM user_devices WHERE user_id = ? AND fcm_token = ?",
            ).bind(user.id, "test-fcm").queryOne { it.getInt("rows") } ?: 0
        }
        assertEquals(0, oldAccountBound)
        val newAccountBound = services.database.transaction { connection ->
            connection.prepareStatement(
                "SELECT COUNT(*) AS rows FROM user_devices WHERE user_id = ? AND fcm_token = ?",
            ).bind(otherUser.id, "test-fcm").queryOne { it.getInt("rows") } ?: 0
        }
        assertEquals(1, newAccountBound)

        val maintenance = services.maintenance.run()
        assertTrue(maintenance.containsKey("syncOperationsPruned"))
    }

    @Test
    fun `health reports live database state and readiness`() = testApplication {
        application { module(config) }

        val health = client.get("/v1/healthz")
        assertEquals(HttpStatusCode.OK, health.status)
        assertContains(health.bodyAsText(), "\"dbState\":\"ok\"")

        val ready = client.get("/v1/readyz")
        assertEquals(HttpStatusCode.OK, ready.status)
        assertContains(ready.bodyAsText(), "\"database\":\"ok\"")
        assertContains(ready.bodyAsText(), "\"auth\":\"ok\"")

        val metricsDenied = client.get("/v1/metrics")
        assertEquals(HttpStatusCode.Unauthorized, metricsDenied.status)

        val metrics = client.get("/v1/metrics") {
            header("Authorization", "Bearer test-jobs-token")
        }
        assertEquals(HttpStatusCode.OK, metrics.status)
        assertContains(metrics.bodyAsText(), "\"requests\"")
        assertContains(metrics.bodyAsText(), "\"routes\"")
    }

    @Test
    fun `content etag matches weak proxy headers`() {
        assertTrue(services.content.etagMatches("W/\"config-2\"", "\"config-2\""))
        assertTrue(services.content.etagMatches("\"config-2\", \"other\"", "\"config-2\""))
        assertFalse(services.content.etagMatches("W/\"config-1\"", "\"config-2\""))
    }

    @Test
    fun `config endpoint returns 304 for weak etags`() = testApplication {
        application { module(config) }
        val first = client.get("/v1/content/config")
        assertEquals(HttpStatusCode.OK, first.status)
        val etag = first.headers[HttpHeaders.ETag] ?: fail("Missing config ETag")
        val weak = if (etag.startsWith("W/")) etag else "W/$etag"
        val second = client.get("/v1/content/config") {
            header(HttpHeaders.IfNoneMatch, weak)
        }
        assertEquals(HttpStatusCode.NotModified, second.status)
    }

    @Test
    fun `client policy blocks force updates and maintenance`() {
        val base = currentConfigPayload()
        try {
            updateConfigPayload { payload ->
                JsonObject(
                    payload + mapOf(
                        "policyEnforcement" to buildJsonObject { put("enabled", true) },
                        "updatePolicy" to buildJsonObject {
                            put("android", buildJsonObject {
                                put("minSupportedVersionCode", 99)
                                put("latestVersionCode", 100)
                                put("forceUpdateEnabled", true)
                                put("storeUrl", "https://play.google.com/store/apps/details?id=com.littlebridge.nudgey")
                            })
                        },
                    ),
                )
            }
            assertIs<ClientPolicyDecision.UpgradeRequired>(services.clientPolicy.evaluate(1))
            assertNull(services.clientPolicy.evaluate(100))

            updateConfigPayload { payload ->
                JsonObject(
                    payload + mapOf(
                        "maintenance" to buildJsonObject {
                            put("enabled", true)
                            put("message", buildJsonObject { put("en", "Back soon") })
                            put("retryAfterSeconds", 60)
                        },
                    ),
                )
            }
            assertIs<ClientPolicyDecision.Maintenance>(services.clientPolicy.evaluate(100))

            updateConfigPayload { payload ->
                JsonObject(payload + mapOf("policyEnforcement" to buildJsonObject { put("enabled", false) }))
            }
            assertNull(services.clientPolicy.evaluate(1))
        } finally {
            runCatching { updateConfigPayload { base } }
        }
    }

    @Test
    fun `policy decisions produce serializable block responses`() {
        val upgrade = ClientPolicyDecision.UpgradeRequired(
            minSupportedVersionCode = 100,
            latestVersionCode = 200,
            storeUrl = "https://store.example/app",
            fallbackUrl = "https://fallback.example/app",
        ).toBlockResponse()
        assertEquals("E-UNSUPPORTED-VERSION", upgrade.code)
        assertEquals(100, upgrade.minSupportedVersionCode)
        assertEquals(200, upgrade.latestVersionCode)
        assertContains(
            apiJson.encodeToString(com.littlebridge.nudgey.api.config.PolicyBlockResponse.serializer(), upgrade),
            "https://store.example/app",
        )

        val maintenance = ClientPolicyDecision.Maintenance(
            message = mapOf("en" to "Back soon", "es" to "Volvemos pronto"),
            recoveryAtEpochMillis = 1_700_000_000_000L,
            retryAfterSeconds = 30,
        ).toBlockResponse()
        assertEquals("E-MAINTENANCE", maintenance.code)
        assertEquals(30, maintenance.retryAfterSeconds)
        assertContains(
            apiJson.encodeToString(com.littlebridge.nudgey.api.config.PolicyBlockResponse.serializer(), maintenance),
            "Volvemos pronto",
        )
    }

    @Test
    fun `dev only routes expose diagnostics and test notification failure`() = testApplication {
        application { module(config.copy(appEnv = "dev")) }
        val auth = "Bearer dev:dev-routes-user:dev-routes@example.com"

        val outbox = client.get("/v1/sync/outbox-status") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, outbox.status)
        assertContains(outbox.bodyAsText(), "client-side")

        val testNotification = client.post("/v1/notifications/test") {
            header("Authorization", auth)
        }
        assertEquals(HttpStatusCode.ServiceUnavailable, testNotification.status)
        assertContains(testNotification.bodyAsText(), "E-SERVER-UNAVAILABLE")
    }

    @Test
    fun `server intercepts unsupported clients before routing`() = testApplication {
        val base = currentConfigPayload()
        updateConfigPayload { payload ->
            JsonObject(
                payload + mapOf(
                    "policyEnforcement" to buildJsonObject { put("enabled", true) },
                    "updatePolicy" to buildJsonObject {
                        put("android", buildJsonObject {
                            put("minSupportedVersionCode", 99)
                            put("latestVersionCode", 100)
                            put("forceUpdateEnabled", true)
                        })
                    },
                ),
            )
        }
        try {
            application { module(config) }
            val response = client.get("/v1/me") {
                header("Authorization", "Bearer dev:policy-user")
                header("X-App-Version-Code", "1")
            }
            assertEquals(HttpStatusCode.UpgradeRequired, response.status)
            assertContains(response.bodyAsText(), "E-UNSUPPORTED-VERSION")
        } finally {
            runCatching { updateConfigPayload { base } }
        }
    }

    @Test
    fun `config exposes app keys and coherent release versions`() {
        val payload = currentConfigPayload()
        val flags = payload["flags"]?.jsonObject ?: fail("Missing flags")
        val expected = setOf(
            "feature.app_gate",
            "feature.app_gate.hard",
            "feature.home",
            "feature.focus",
            "feature.settings",
            "feature.missions",
            "feature.progress",
            "feature.activities",
            "feature.notifications",
            "feature.deeplinks",
            "feature.telemetry",
            "feature.backend",
            "feature.sync",
            "feature.themes",
            "feature.content.remote",
        )
        assertEquals(expected, flags.keys)
        assertTrue(flags.values.all { it.jsonPrimitive.booleanOrNull == true })
        assertFalse(flags.containsKey("sync.enable"))
        assertFalse(flags.containsKey("backend.enable"))
        assertFalse(flags.containsKey("content.serverDriven"))

        val android = payload["updatePolicy"]?.jsonObject
            ?.get("android")?.jsonObject ?: fail("Missing android update policy")
        assertEquals("1.4.0", android["latestVersion"]?.jsonPrimitive?.content)
        assertEquals("1.4.0", android["latestVersionName"]?.jsonPrimitive?.content)
        assertEquals(1002002, android["latestVersionCode"]?.jsonPrimitive?.int)
        assertEquals("1.4.0", android["softPromptVersion"]?.jsonPrimitive?.content)
        assertEquals(1002002, android["softPromptVersionCode"]?.jsonPrimitive?.int)
        assertEquals("1.2.0", android["minSupportedVersion"]?.jsonPrimitive?.content)
        assertEquals(1002000, android["minSupportedVersionCode"]?.jsonPrimitive?.int)
        assertEquals("1.4.0", payload["latestAppVersion"]?.jsonPrimitive?.content)
    }

    @Test
    fun `admin config cms routes are retired`() = testApplication {
        application { module(config) }
        assertEquals(HttpStatusCode.NotFound, client.get("/v1/admin/me").status)
        assertEquals(HttpStatusCode.NotFound, client.get("/v1/admin/config").status)
        assertEquals(HttpStatusCode.NotFound, client.post("/v1/admin/config/publish").status)
        val retiredTables = services.database.withConnection { connection ->
            connection.prepareStatement(
                """
                SELECT tablename FROM pg_tables
                WHERE schemaname = 'public'
                  AND tablename IN ('admin_roles','config_versions','config_drafts','flag_registry','audit_log')
                """.trimIndent(),
            ).queryList { it.getString("tablename") }
        }
        assertTrue(retiredTables.isEmpty(), "CMS tables still present: $retiredTables")
    }


    @Test
    fun `http lifecycle account content and sync routes are wired`() = testApplication {
        application { module(config) }
        val auth = "Bearer dev:http-lifecycle-user:lifecycle@example.com"

        val me = client.get("/v1/me") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, me.status)
        assertContains(me.bodyAsText(), "\"userId\"")

        val prefs = client.get("/v1/me/preferences") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, prefs.status)
        val prefEtag = prefs.headers[HttpHeaders.ETag] ?: fail("Missing preferences ETag")
        val prefsNotModified = client.get("/v1/me/preferences") {
            header("Authorization", auth)
            header(HttpHeaders.IfNoneMatch, "W/$prefEtag")
        }
        assertEquals(HttpStatusCode.NotModified, prefsNotModified.status)

        listOf(
            "/v1/bootstrap",
            "/v1/content/missions",
            "/v1/content/quotes",
            "/v1/content/reminder-templates",
            "/v1/content/activities?category=MOVE&energy=LOW&durationBand=short",
        ).forEach { path ->
            val response = client.get(path)
            assertEquals(HttpStatusCode.OK, response.status, path)
        }

        val configResponse = client.get("/v1/content/config")
        assertEquals(HttpStatusCode.OK, configResponse.status)
        val configBody = configResponse.bodyAsText()
        assertContains(configBody, "feature.app_gate.hard")
        assertContains(configBody, "1002002")

        val clientId = UUID.randomUUID().toString()
        val device = client.post("/v1/devices") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody(
                """{"clientId":"$clientId","platform":"android","appVersion":"1.4.0","locale":"en-US","timezone":"UTC","deviceModel":"LM-F100"}""",
            )
        }
        assertEquals(HttpStatusCode.OK, device.status)

        val patched = client.patch("/v1/devices/$clientId") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody("""{"fcmToken":"token-http","topics":["announcements"]}""")
        }
        assertEquals(HttpStatusCode.OK, patched.status)
        assertContains(patched.bodyAsText(), clientId)

        val missingDevice = client.patch("/v1/devices/${UUID.randomUUID()}") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody("""{"fcmToken":"token-http"}""")
        }
        assertEquals(HttpStatusCode.NotFound, missingDevice.status)

        val feedbackKey = UUID.randomUUID().toString()
        val feedbackBody = """{"message":"Loving the app","category":"IDEA","consentDiagnostics":true}"""
        val feedback = client.post("/v1/feedback") {
            header("Authorization", auth)
            header("Idempotency-Key", feedbackKey)
            contentType(ContentType.Application.Json)
            setBody(feedbackBody)
        }
        assertEquals(HttpStatusCode.Accepted, feedback.status)
        assertContains(feedback.bodyAsText(), "\"feedbackId\"")
        val feedbackReplay = client.post("/v1/feedback") {
            header("Authorization", auth)
            header("Idempotency-Key", feedbackKey)
            contentType(ContentType.Application.Json)
            setBody(feedbackBody)
        }
        assertEquals(HttpStatusCode.Accepted, feedbackReplay.status)
        assertContains(feedbackReplay.bodyAsText(), "\"feedbackId\"")

        val now = System.currentTimeMillis()
        val focusSessionId = UUID.randomUUID().toString()
        val activitySessionId = UUID.randomUUID().toString()
        val pushBody = """
            {"operations":[
              {"operationId":"${UUID.randomUUID()}","type":"FOCUS_SESSION_COMPLETED","schemaVersion":1,"occurredAtEpochMillis":$now,"payload":{"sessionId":"$focusSessionId","startedAtEpochMillis":${now - 600_000},"completedAtEpochMillis":$now,"timezone":"UTC","durationSeconds":600}},
              {"operationId":"${UUID.randomUUID()}","type":"ACTIVITY_SESSION_COMPLETED","schemaVersion":1,"occurredAtEpochMillis":$now,"payload":{"sessionId":"$activitySessionId","activityId":"go-for-a-walk","startedAtEpochMillis":${now - 300_000},"completedAtEpochMillis":$now,"timezone":"UTC","durationSeconds":300}},
              {"operationId":"${UUID.randomUUID()}","type":"PREFERENCES_UPDATED","schemaVersion":1,"occurredAtEpochMillis":$now,"payload":{"preferences":{"defaultDurationMinutes":35,"focusSound":"OCEAN","dailyGoalSessions":2},"baseRowVersion":1}},
              {"operationId":"${UUID.randomUUID()}","type":"PROFILE_UPDATED","schemaVersion":1,"occurredAtEpochMillis":$now,"payload":{"displayName":"Lifecycle Tester"}},
              {"operationId":"${UUID.randomUUID()}","type":"MISSION_CLAIM","schemaVersion":1,"occurredAtEpochMillis":$now,"payload":{"missionId":"focus_25","timezone":"UTC"}},
              {"operationId":"${UUID.randomUUID()}","type":"UNKNOWN_OP","schemaVersion":1,"occurredAtEpochMillis":$now,"payload":{}}
            ]}
        """.trimIndent()
        val push = client.post("/v1/sync/push") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody(pushBody)
        }
        assertEquals(HttpStatusCode.OK, push.status)
        val pushText = push.bodyAsText()
        assertContains(pushText, "\"applied\"")
        assertContains(pushText, "\"rejected\"")

        val invalidPush = client.post("/v1/sync/push") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody("{not json")
        }
        assertEquals(HttpStatusCode.BadRequest, invalidPush.status)

        val tooManyOps = (1..101).joinToString(",") {
            """{"operationId":"${UUID.randomUUID()}","type":"UNKNOWN_OP","occurredAtEpochMillis":$now,"payload":{}}"""
        }
        val oversizedPush = client.post("/v1/sync/push") {
            header("Authorization", auth)
            contentType(ContentType.Application.Json)
            setBody("""{"operations":[$tooManyOps]}""")
        }
        assertEquals(HttpStatusCode.PayloadTooLarge, oversizedPush.status)

        val outbox = client.get("/v1/sync/outbox-status") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.NotFound, outbox.status)

        val balance = client.get("/v1/rewards/balance") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, balance.status)

        val claimKey = UUID.randomUUID().toString()
        val claimBody = """{"occurredAtEpochMillis":$now,"timezone":"UTC"}"""
        val claimRejected = client.post("/v1/missions/does_not_exist/claim") {
            header("Authorization", auth)
            header("Idempotency-Key", claimKey)
            contentType(ContentType.Application.Json)
            setBody(claimBody)
        }
        assertEquals(HttpStatusCode.OK, claimRejected.status)
        assertContains(claimRejected.bodyAsText(), "E-MISSION-NOT-ELIGIBLE")
        val claimReplay = client.post("/v1/missions/does_not_exist/claim") {
            header("Authorization", auth)
            header("Idempotency-Key", claimKey)
            contentType(ContentType.Application.Json)
            setBody(claimBody)
        }
        assertEquals(HttpStatusCode.OK, claimReplay.status)
        assertContains(claimReplay.bodyAsText(), "E-MISSION-NOT-ELIGIBLE")

        val notifications = client.get("/v1/notifications") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, notifications.status)
        val notificationId = apiJson.parseToJsonElement(notifications.bodyAsText()).jsonObject["data"]
            ?.jsonObject?.get("items")?.jsonArray?.firstOrNull()
            ?.jsonObject?.get("id")?.jsonPrimitive?.content
            ?: fail("No seeded notification")
        val read = client.post("/v1/notifications/$notificationId/read") {
            header("Authorization", auth)
        }
        assertEquals(HttpStatusCode.Accepted, read.status)
        assertContains(read.bodyAsText(), "readAtEpochMillis")
        val badRead = client.post("/v1/notifications/not-a-uuid/read") {
            header("Authorization", auth)
        }
        assertEquals(HttpStatusCode.BadRequest, badRead.status)
        val testNotification = client.post("/v1/notifications/test") {
            header("Authorization", auth)
        }
        assertEquals(HttpStatusCode.Forbidden, testNotification.status)

        val exportKey = UUID.randomUUID().toString()
        val exportRequest = client.post("/v1/me/export") {
            header("Authorization", auth)
            header("Idempotency-Key", exportKey)
        }
        assertEquals(HttpStatusCode.Accepted, exportRequest.status)
        val exportJobId = bodyField(exportRequest.bodyAsText(), "jobId")
        var exportDone = false
        repeat(100) {
            val status = client.get("/v1/me/export/$exportJobId") { header("Authorization", auth) }
            assertEquals(HttpStatusCode.OK, status.status)
            if (status.bodyAsText().contains("\"status\":\"done\"")) {
                exportDone = true
                return@repeat
            }
            delay(25)
        }
        assertTrue(exportDone, "Export did not finish")
        val exportReplay = client.post("/v1/me/export") {
            header("Authorization", auth)
            header("Idempotency-Key", exportKey)
        }
        assertEquals(HttpStatusCode.Accepted, exportReplay.status)
        assertEquals(exportJobId, bodyField(exportReplay.bodyAsText(), "jobId"))
        val download = client.get("/v1/me/export/$exportJobId/download") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.OK, download.status)
        assertContains(download.headers[HttpHeaders.ContentDisposition].orEmpty(), "nudgey-export.json")
        val exported = download.bodyAsText()
        listOf(
            "profile",
            "preferences",
            "devices",
            "focusSessions",
            "activitySessions",
            "progress",
            "missionClaims",
            "xpLedger",
            "feedback",
        ).forEach { field -> assertContains(exported, field) }
        assertContains(exported, focusSessionId)
        assertContains(exported, activitySessionId)

        val deletion = client.delete("/v1/me") {
            header("Authorization", auth)
            header("Idempotency-Key", UUID.randomUUID().toString())
        }
        assertEquals(HttpStatusCode.Accepted, deletion.status)
        val deletionJobId = bodyField(deletion.bodyAsText(), "jobId")
        val deletionStatusToken = bodyField(deletion.bodyAsText(), "statusToken")
        assertTrue(deletionStatusToken.length >= 32, "Deletion status token is too short")
        // Deleting the Firebase identity invalidates the bearer token, so the
        // user's token cannot authenticate status polling anymore.
        val staleBearerPoll = client.get("/v1/me/deletion/$deletionJobId") {
            header("Authorization", auth)
        }
        assertEquals(HttpStatusCode.Unauthorized, staleBearerPoll.status)
        val wrongStatusToken = client.get("/v1/me/deletion/$deletionJobId") {
            header("X-Deletion-Token", "not-the-status-token")
        }
        assertEquals(HttpStatusCode.NotFound, wrongStatusToken.status)
        var deletionDone = false
        repeat(100) {
            val status = client.get("/v1/me/deletion/$deletionJobId") {
                header("X-Deletion-Token", deletionStatusToken)
            }
            assertEquals(HttpStatusCode.OK, status.status)
            if (status.bodyAsText().contains("\"status\":\"done\"")) {
                deletionDone = true
                return@repeat
            }
            delay(25)
        }
        assertTrue(deletionDone, "Deletion did not finish")

        val afterDelete = client.get("/v1/me") { header("Authorization", auth) }
        assertEquals(HttpStatusCode.Unauthorized, afterDelete.status)
    }

    @Test
    fun `anonymous guest tokens are rejected by cloud routes`() = testApplication {
        application { module(config) }
        val response = client.get("/v1/me") {
            header("Authorization", "Bearer dev:anon:guest-local")
        }
        assertEquals(HttpStatusCode.Forbidden, response.status)
        assertContains(response.bodyAsText(), "E-GUEST-LOCAL-ONLY")
    }

    private fun bodyField(body: String, field: String): String =
        Regex("\"$field\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.get(1)
            ?: fail("Missing $field in $body")

    @Test
    fun `notification pagination cursors round trip and reject bad input`() {
        val principal = AuthPrincipal("notify-pages-user", "pages@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)
        val first = services.notifications.list(user.id, null, 1)
        val cursor = first.nextCursor
        if (cursor != null) {
            val second = services.notifications.list(user.id, cursor, 1)
            assertTrue(second.items.isNotEmpty())
        }
        try {
            services.notifications.list(user.id, "not-a-cursor", 1)
            fail("Expected invalid cursor rejection")
        } catch (e: ApiException) {
            assertEquals(400, e.status.value)
        }
        try {
            services.notifications.markRead(user.id, UUID.randomUUID().toString())
            fail("Expected missing notification rejection")
        } catch (e: ApiException) {
            assertEquals(404, e.status.value)
        }
    }

    @Test
    fun `restricted runtime role can validate and no-op migrate`() {
        val role = "nudgey_runtime_role_test"
        services.database.withConnection { connection ->
            connection.createStatement().use { statement ->
                statement.execute(
                    """
                    DO ${'$'}${'$'}
                    BEGIN
                        IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = '$role') THEN
                            CREATE ROLE $role LOGIN PASSWORD 'test';
                        END IF;
                    END
                    ${'$'}${'$'};
                    """.trimIndent(),
                )
                statement.execute("GRANT USAGE ON SCHEMA public TO $role")
                statement.execute("GRANT SELECT ON TABLE public.flyway_schema_history TO $role")
            }
        }
        val dataSource = HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = postgres.getJdbcUrl("postgres", "postgres")
                username = role
                password = "test"
                maximumPoolSize = 4
                connectionTimeout = 5_000
            },
        )
        try {
            val flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load()
            flyway.validate()
            val result = flyway.migrate()
            assertEquals(0, result.migrationsExecuted)
        } finally {
            dataSource.close()
        }
    }

    @Test
    fun `notification cursor preserves microsecond timestamps and legacy cursors`() {
        val principal = AuthPrincipal("notify-precision-user", "precision@example.com", true, null, false)
        val user = services.account.resolveActiveUser(principal)
        val repository = NotificationRepository(apiJson)
        val firstId = UUID.fromString("00000000-0000-4000-8000-0000000000a1")
        val secondId = UUID.fromString("00000000-0000-4000-8000-0000000000a2")
        val timestamp = OffsetDateTime.of(2030, 1, 1, 12, 0, 0, 123_456_000, ZoneOffset.UTC)

        services.database.transaction { connection ->
            val insertSql = """
                INSERT INTO announcements (id, category, copy, action, published_at, expires_at)
                VALUES (?, 'TIP', '{"en":{"title":"t","body":"b"}}'::jsonb, '{"type":"none"}'::jsonb, ?, NULL)
            """.trimIndent()
            try {
                listOf(firstId, secondId).forEach { id ->
                    connection.prepareStatement(insertSql).bind(id, timestamp).update()
                }

                val firstPage = repository.list(connection, user.id, null, 1)
                assertEquals(secondId.toString(), firstPage.items.single().id)
                val cursor = repository.decodeCursor(firstPage.nextCursor)
                assertNotNull(cursor)
                assertEquals(timestamp.toInstant(), cursor.publishedAt.toInstant())
                val secondPage = repository.list(connection, user.id, cursor, 1)
                assertEquals(firstId.toString(), secondPage.items.single().id)
            } finally {
                connection.prepareStatement("DELETE FROM announcements WHERE id IN (?, ?)")
                    .bind(firstId, secondId)
                    .update()
            }
        }

        val legacyRaw = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("123456:${firstId}".toByteArray(Charsets.UTF_8))
        val legacy = repository.decodeCursor(legacyRaw)
        assertNotNull(legacy)
        assertEquals(123_456L, legacy.publishedAt.toInstant().toEpochMilli())
    }

    private fun currentConfigPayload(): JsonObject = services.database.withConnection { connection ->
        connection.prepareStatement(
            """
            SELECT p.payload
            FROM content_revisions c
            JOIN content_payloads p ON p.kind = c.kind AND p.revision = c.revision
            WHERE c.kind = 'config'
            """.trimIndent(),
        ).queryOne { it.getString("payload") }
    }.let { apiJson.parseToJsonElement(it ?: error("Config revision missing")).jsonObject }

    private fun updateConfigPayload(transform: (JsonObject) -> JsonObject): JsonObject {
        val updated = services.database.transaction { connection ->
            val row = connection.prepareStatement(
                """
                SELECT p.revision, p.payload
                FROM content_revisions c
                JOIN content_payloads p ON p.kind = c.kind AND p.revision = c.revision
                WHERE c.kind = 'config'
                """.trimIndent(),
            ).queryOne { it.getInt("revision") to it.getString("payload") }
                ?: error("Config revision missing")
            val nextRevision = row.first + 1
            val payload = transform(apiJson.parseToJsonElement(row.second).jsonObject)
            connection.prepareStatement(
                """
                INSERT INTO content_payloads (kind, revision, locales, payload)
                VALUES ('config', ?, ARRAY['en'], ?::jsonb)
                """.trimIndent(),
            ).bind(nextRevision, payload.toString()).update()
            connection.prepareStatement(
                "UPDATE content_revisions SET revision = ? WHERE kind = 'config'",
            ).bind(nextRevision).update()
            payload
        }
        services.clientPolicy.invalidate()
        return updated
    }
}
