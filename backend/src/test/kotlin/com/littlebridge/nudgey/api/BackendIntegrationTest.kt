package com.littlebridge.nudgey.api

import com.littlebridge.nudgey.api.account.AccountService
import com.littlebridge.nudgey.api.account.DevicePatchRequest
import com.littlebridge.nudgey.api.account.DeviceRegistrationRequest
import com.littlebridge.nudgey.api.admin.ClientPolicyDecision
import com.littlebridge.nudgey.api.admin.PreviewConfigRequest
import com.littlebridge.nudgey.api.admin.PublishConfigRequest
import com.littlebridge.nudgey.api.admin.RollbackConfigRequest
import com.littlebridge.nudgey.api.admin.SaveConfigDraftRequest
import com.littlebridge.nudgey.api.admin.UpsertRegistryEntryRequest
import com.littlebridge.nudgey.api.idempotency.IdempotencyResult
import com.littlebridge.nudgey.api.missions.MissionRepository
import com.littlebridge.nudgey.api.auth.AuthPrincipal
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.apiJson
import com.littlebridge.nudgey.api.sync.SyncOperation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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

        val jobId = services.deletion.request(principal, null)
        var status = services.deletion.status(principal, jobId)
        var attempts = 0
        while (status.status != "done" && status.status != "failed" && attempts < 100) {
            Thread.sleep(50)
            status = services.deletion.status(principal, jobId)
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
    fun `admin config publishes atomically and rolls back`() {
        val current = services.adminConfig.current()
        val published = services.adminConfig.publish(
            actorUid = "admin-test",
            request = PublishConfigRequest(
                expectedRevision = current.revision,
                notes = "integration publish",
                payload = current.payload,
            ),
        )

        assertEquals(current.revision + 1, published.revision)
        assertEquals("admin-test", published.authorUid)
        assertTrue(services.adminConfig.history().items.any {
            it.revision == published.revision && it.state == "published"
        })
        assertTrue(services.adminConfig.audit().items.any {
            it.action == "config.publish" && it.actorUid == "admin-test"
        })

        val rollback = services.adminConfig.rollback(
            actorUid = "admin-test",
            request = RollbackConfigRequest(
                expectedRevision = published.revision,
                targetRevision = current.revision,
                notes = "integration rollback",
            ),
        )

        assertEquals(published.revision + 1, rollback.revision)
        assertEquals(current.payload, rollback.payload)
        assertTrue(services.adminConfig.audit().items.any {
            it.action == "config.rollback" && it.actorUid == "admin-test"
        })
    }

    @Test
    fun `admin config rejects stale revision and invalid values`() {
        val current = services.adminConfig.current()
        val stale = assertFailsWith<ApiException> {
            services.adminConfig.publish(
                actorUid = "admin-test",
                request = PublishConfigRequest(
                    expectedRevision = current.revision - 1,
                    payload = current.payload,
                ),
            )
        }
        assertEquals(HttpStatusCode.Conflict, stale.status)

        val invalid = assertFailsWith<ApiException> {
            services.adminConfig.publish(
                actorUid = "admin-test",
                request = PublishConfigRequest(
                    expectedRevision = current.revision,
                    payload = buildJsonObject {
                        put("values", buildJsonObject {
                            put("config.unknown", JsonPrimitive(1))
                        })
                    },
                ),
            )
        }
        assertEquals(HttpStatusCode.BadRequest, invalid.status)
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
        val base = services.adminConfig.current()
        try {
            val forcePayload = JsonObject(
                base.payload + mapOf(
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
            val forced = services.adminConfig.publish(
                "admin-test",
                PublishConfigRequest(base.revision, "force policy test", forcePayload),
            )
            assertIs<ClientPolicyDecision.UpgradeRequired>(services.clientPolicy.evaluate(1))
            assertNull(services.clientPolicy.evaluate(100))

            val maintenancePayload = JsonObject(
                forcePayload + mapOf(
                    "maintenance" to buildJsonObject {
                        put("enabled", true)
                        put("message", buildJsonObject { put("en", "Back soon") })
                        put("retryAfterSeconds", 60)
                    },
                ),
            )
            services.adminConfig.publish(
                "admin-test",
                PublishConfigRequest(forced.revision, "maintenance policy test", maintenancePayload),
            )
            assertIs<ClientPolicyDecision.Maintenance>(services.clientPolicy.evaluate(100))
        } finally {
            runCatching {
                services.adminConfig.publish(
                    "admin-test",
                    PublishConfigRequest(
                        services.adminConfig.current().revision,
                        "policy cleanup",
                        base.payload,
                    ),
                )
            }
        }
    }

    @Test
    fun `admin registry and historical revision are readable`() {
        val registry = services.adminConfig.registry()
        assertTrue(registry.items.size >= 25)
        assertTrue(registry.items.any { it.key == "feature.home" && it.kind == "flag" })
        assertTrue(registry.items.any { it.key == "feature.app_gate" && it.kind == "flag" })
        assertTrue(registry.items.any { it.key == "feature.app_gate.hard" && it.kind == "flag" })
        assertTrue(registry.items.any {
            it.key == "config.focus.defaultMinutes" && it.type == "INT"
        })
        assertTrue(services.adminRoles.roles().items.isEmpty())

        val current = services.adminConfig.current()
        val historical = services.adminConfig.revision(current.revision)
        assertEquals(current.revision, historical.revision)
        assertEquals(current.payload, historical.payload)
    }

    @Test
    fun `admin roles grant revoke and tombstone claims`() {
        val uid = "role-test-user"
        val actor = "role-test-admin"
        try {
            assertFalse(services.adminRoles.resolveAdmin(uid, claimAdmin = false))
            assertTrue(services.adminRoles.resolveAdmin(uid, claimAdmin = true))

            val granted = services.adminRoles.grant(actor, uid)
            assertEquals("admin", granted.role)
            assertNull(granted.revokedAtEpochMillis)
            assertTrue(services.adminRoles.resolveAdmin(uid, claimAdmin = false))
            assertTrue(services.adminRoles.roles().items.any {
                it.uid == uid && it.revokedAtEpochMillis == null
            })

            val revoked = services.adminRoles.revoke(actor, uid)
            assertNotNull(revoked.revokedAtEpochMillis)
            assertFalse(services.adminRoles.resolveAdmin(uid, claimAdmin = false))
            assertFalse(services.adminRoles.resolveAdmin(uid, claimAdmin = true))

            val regranted = services.adminRoles.grant(actor, uid)
            assertNull(regranted.revokedAtEpochMillis)
            assertTrue(services.adminRoles.resolveAdmin(uid, claimAdmin = false))

            val actions = services.adminConfig.audit(limit = 500).items
                .filter { it.entityId == uid }
            assertTrue(actions.any { it.action == "admin.role.grant" && it.actorUid == actor })
            assertTrue(actions.any { it.action == "admin.role.revoke" && it.actorUid == actor })
        } finally {
            services.database.withConnection { connection ->
                connection.prepareStatement("DELETE FROM admin_roles WHERE uid = ?").apply {
                    setString(1, uid)
                }.executeUpdate()
                connection.prepareStatement("DELETE FROM audit_log WHERE entity_id = ?").apply {
                    setString(1, uid)
                }.executeUpdate()
            }
        }
    }

    @Test
    fun `admin role rejects invalid uid`() {
        assertFailsWith<ApiException> {
            services.adminRoles.grant("role-test-admin", "   ")
        }
    }

    @Test
    fun `admin registry upsert validates and audits`() {
        val key = "test.registry.flag"
        try {
            val created = services.adminConfig.upsertRegistry(
                "admin-test",
                key,
                UpsertRegistryEntryRequest(
                    kind = "flag",
                    type = "BOOL",
                    description = "Test flag",
                    owner = "tests",
                ),
            )
            assertEquals("flag", created.kind)
            assertEquals("BOOL", created.type)
            assertTrue(services.adminConfig.registry().items.any {
                it.key == key && it.constraints.isEmpty()
            })

            val updated = services.adminConfig.upsertRegistry(
                "admin-test",
                key,
                UpsertRegistryEntryRequest(
                    kind = "flag",
                    type = "BOOL",
                    description = "Updated flag",
                    owner = "tests",
                    constraints = buildJsonObject { put("note", "x") },
                ),
            )
            assertEquals("Updated flag", updated.description)
            assertEquals("x", updated.constraints["note"]?.jsonPrimitive?.content)

            val conflict = assertFailsWith<ApiException> {
                services.adminConfig.upsertRegistry(
                    "admin-test",
                    key,
                    UpsertRegistryEntryRequest(kind = "value", type = "INT"),
                )
            }
            assertEquals(HttpStatusCode.Conflict, conflict.status)

            assertFailsWith<ApiException> {
                services.adminConfig.upsertRegistry(
                    "admin-test",
                    "bad key!",
                    UpsertRegistryEntryRequest(kind = "flag", type = "BOOL"),
                )
            }
            assertFailsWith<ApiException> {
                services.adminConfig.upsertRegistry(
                    "admin-test",
                    "test.registry.badtype",
                    UpsertRegistryEntryRequest(kind = "flag", type = "BANANA"),
                )
            }
            assertTrue(services.adminConfig.audit(limit = 500).items.any {
                it.action == "registry.upsert" && it.entityId == key && it.actorUid == "admin-test"
            })
        } finally {
            services.database.withConnection { connection ->
                connection.prepareStatement("DELETE FROM flag_registry WHERE key = ?").apply {
                    setString(1, key)
                }.executeUpdate()
                connection.prepareStatement("DELETE FROM audit_log WHERE entity_id = ?").apply {
                    setString(1, key)
                }.executeUpdate()
            }
        }
    }

    @Test
    fun `admin config draft previews and is consumed by publish`() {
        val current = services.adminConfig.current()
        val payload = JsonObject(current.payload + ("draftProbe" to JsonPrimitive("yes")))
        try {
            services.adminConfig.discardDraft("admin-test")

            val saved = services.adminConfig.saveDraft(
                "admin-test",
                SaveConfigDraftRequest(expectedRevision = current.revision, payload = payload),
            )
            assertEquals(current.revision, saved.baseRevision)
            assertEquals("yes", saved.payload["draftProbe"]?.jsonPrimitive?.content)
            assertTrue(services.adminConfig.audit(limit = 500).items.any {
                it.action == "config.draft.save" && it.entityId == "prod"
            })

            val stale = assertFailsWith<ApiException> {
                services.adminConfig.saveDraft(
                    "admin-test",
                    SaveConfigDraftRequest(current.revision + 7, payload),
                )
            }
            assertEquals(HttpStatusCode.Conflict, stale.status)

            val preview = services.adminConfig.preview(
                PreviewConfigRequest(payload = payload, baseRevision = current.revision),
            )
            assertTrue(preview.valid)
            assertEquals(current.revision + 1, preview.proposedRevision)
            assertTrue(preview.diff.any { it.path == "draftProbe" && it.kind == "added" })

            val invalid = services.adminConfig.preview(
                PreviewConfigRequest(
                    payload = JsonObject(current.payload + ("schemaVersion" to JsonPrimitive(99))),
                ),
            )
            assertFalse(invalid.valid)
            assertTrue(invalid.errors.isNotEmpty())

            services.adminConfig.publish(
                "admin-test",
                PublishConfigRequest(current.revision, "draft consumption test", current.payload),
            )
            assertNull(services.adminConfig.draft().draft)
        } finally {
            services.adminConfig.discardDraft("admin-test")
            services.database.withConnection { connection ->
                connection.prepareStatement("DELETE FROM audit_log WHERE entity = 'config_draft'")
                    .executeUpdate()
            }
        }
    }

    @Test
    fun `server intercepts unsupported clients before routing`() = testApplication {
        val base = services.adminConfig.current()
        val forcePayload = JsonObject(
            base.payload + mapOf(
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
        services.adminConfig.publish(
            "admin-test",
            PublishConfigRequest(base.revision, "interceptor test", forcePayload),
        )
        try {
            application { module(config) }
            val response = client.get("/v1/me") {
                header("Authorization", "Bearer dev:policy-user")
                header("X-App-Version-Code", "1")
            }
            assertEquals(HttpStatusCode.UpgradeRequired, response.status)
            assertContains(response.bodyAsText(), "E-UNSUPPORTED-VERSION")
        } finally {
            runCatching {
                services.adminConfig.publish(
                    "admin-test",
                    PublishConfigRequest(
                        services.adminConfig.current().revision,
                        "interceptor cleanup",
                        base.payload,
                    ),
                )
            }
        }
    }
}
