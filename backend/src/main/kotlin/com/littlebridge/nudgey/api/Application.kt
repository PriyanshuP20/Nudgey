package com.littlebridge.nudgey.api

import com.littlebridge.nudgey.api.account.accountRoutes
import com.littlebridge.nudgey.api.admin.ClientPolicyDecision
import com.littlebridge.nudgey.api.admin.adminConfigRoutes
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.content.contentRoutes
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.Problem
import com.littlebridge.nudgey.api.http.RequestIdPlugin
import com.littlebridge.nudgey.api.http.apiJson
import com.littlebridge.nudgey.api.http.notFound
import com.littlebridge.nudgey.api.http.requestId
import com.littlebridge.nudgey.api.http.unauthorized
import com.littlebridge.nudgey.api.jobs.internalRoutes
import com.littlebridge.nudgey.api.lifecycle.lifecycleRoutes
import com.littlebridge.nudgey.api.missions.missionRoutes
import com.littlebridge.nudgey.api.notifications.notificationRoutes
import com.littlebridge.nudgey.api.sync.syncRoutes
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.defaultheaders.DefaultHeaders
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.request.uri
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.util.AttributeKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.slf4j.event.Level
import java.security.MessageDigest

fun main() {
    val config = AppConfig.fromEnv()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") {
        module(config)
    }.start(wait = true)
}

fun Application.module(config: AppConfig = AppConfig.fromEnv()) {
    val services = AppServices(config)
    services.database.initialize()
    services.resumeDurableJobs()
    monitor.subscribe(ApplicationStopped) { services.close() }

    install(RequestIdPlugin)
    install(ContentNegotiation) { json(apiJson) }
    install(DefaultHeaders) {
        header("X-Content-Type-Options", "nosniff")
    }
    install(CORS) {
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Accept)
        allowHeader(HttpHeaders.IfMatch)
        allowHeader(HttpHeaders.IfNoneMatch)
        config.dashboardOrigins.forEach { origin ->
            val uri = runCatching { java.net.URI(origin) }.getOrNull()
            val scheme = uri?.scheme?.lowercase() ?: "https"
            val host = uri?.rawAuthority
                ?: origin.removePrefix("https://").removePrefix("http://").substringBefore('/')
            allowHost(host, schemes = listOf(scheme))
        }
    }
    install(CallLogging) {
        level = Level.INFO
        format { call ->
            val status = call.response.status()?.value ?: 0
            "${call.request.httpMethod.value} ${call.request.uri} -> $status rid=${call.requestId()}"
        }
    }
    install(
        createApplicationPlugin("MetricsPlugin") {
            onCall { call -> call.attributes.put(metricsStartKey, System.nanoTime()) }
            onCallRespond { call, _ ->
                val start = call.attributes.getOrNull(metricsStartKey) ?: return@onCallRespond
                services.metrics.record(
                    method = call.request.httpMethod.value,
                    path = call.request.path(),
                    status = call.response.status()?.value ?: 0,
                    durationNanos = System.nanoTime() - start,
                )
            }
        },
    )
    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respondProblem(cause)
        }
        exception<ContentTransformationException> { call, _ ->
            call.respondProblem(
                ApiException(HttpStatusCode.BadRequest, "E-VALIDATION", "Invalid request", "Request body is malformed."),
            )
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled request failure rid=${call.requestId()}", cause)
            call.respondProblem(
                ApiException(
                    HttpStatusCode.InternalServerError,
                    "E-INTERNAL",
                    "Internal error",
                    "The server could not complete the request.",
                ),
            )
        }
    }

    routing {
        get("/v1") {
            call.respond(
                buildJsonObject {
                    put("service", "nudgey-backend")
                    put("api", "v1")
                    put("appEnv", config.appEnv)
                },
            )
        }
        get("/v1/healthz") {
            // Liveness: the process answers even when dependencies are down,
            // but dbState reports the real connection state instead of echoing
            // configuration. Readiness (DB + auth) lives at /v1/readyz.
            val databaseReady = services.database.ready()
            val dbState = when {
                !services.database.configured -> "not_configured"
                databaseReady -> "ok"
                else -> "down"
            }
            call.respond(
                HealthResponse(
                    status = "ok",
                    app = "nudgey-backend",
                    appEnv = config.appEnv,
                    dbState = dbState,
                    epochMs = System.currentTimeMillis(),
                ),
            )
        }
        get("/v1/readyz") {
            val databaseReady = services.database.ready()
            val authReady = services.auth.configured
            val ready = databaseReady && authReady
            val dbState = when {
                !services.database.configured -> "not_configured"
                databaseReady -> "ok"
                else -> "down"
            }
            call.respond(
                if (ready) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable,
                ReadyResponse(
                    status = if (ready) "ready" else "degraded",
                    checks = mapOf(
                        "database" to dbState,
                        "auth" to if (authReady) "ok" else "not_configured",
                    ),
                ),
            )
        }
        get("/v1/metrics") {
            val token = config.internalJobsToken
            if (token.isNullOrBlank()) notFound()
            val supplied = call.request.headers[HttpHeaders.Authorization]
            val expected = "Bearer $token"
            if (supplied == null || !MessageDigest.isEqual(expected.toByteArray(), supplied.toByteArray())) {
                unauthorized("E-UNAUTHORIZED", "A valid internal token is required")
            }
            call.respond(services.metrics.snapshot())
        }

        internalRoutes(services)

        route("/v1") {
            intercept(ApplicationCallPipeline.Call) {
                val call = context
                val path = call.request.path()
                if (call.request.httpMethod == HttpMethod.Options ||
                    path.startsWith("/v1/admin") ||
                    path in CLIENT_POLICY_EXEMPT
                ) {
                    return@intercept
                }
                val versionCode = call.request.headers["X-App-Version-Code"]?.toIntOrNull()
                when (val decision = services.clientPolicy.evaluate(versionCode)) {
                    null -> Unit
                    else -> {
                        val status = if (decision is ClientPolicyDecision.UpgradeRequired) {
                            HttpStatusCode.UpgradeRequired
                        } else {
                            HttpStatusCode.ServiceUnavailable
                        }
                        call.respond(status, decision.toBlockResponse())
                        finish()
                    }
                }
            }
            accountRoutes(services)
            adminConfigRoutes(services)
            contentRoutes(services)
            syncRoutes(services)
            missionRoutes(services)
            notificationRoutes(services)
            lifecycleRoutes(services)
        }
    }
}

private suspend fun io.ktor.server.application.ApplicationCall.respondProblem(exception: ApiException) {
    val problem = Problem(
        type = "https://nudgey.app/errors/${exception.code.lowercase()}",
        title = exception.message,
        status = exception.status.value,
        code = exception.code,
        detail = exception.detail,
        requestId = requestId(),
    )
    respondText(
        apiJson.encodeToString(Problem.serializer(), problem),
        ContentType("application", "problem+json"),
        exception.status,
    )
}

@Serializable
data class HealthResponse(
    val status: String = "ok",
    val app: String = "nudgey-backend",
    val appEnv: String,
    val dbState: String = "ok",
    val epochMs: Long = System.currentTimeMillis(),
)

@Serializable
data class ReadyResponse(
    val status: String,
    val checks: Map<String, String>,
)

private val metricsStartKey = AttributeKey<Long>("nudgey-metrics-start")

/** Config/health/admin remain reachable while a client policy is blocking. */
private val CLIENT_POLICY_EXEMPT = setOf(
    "/v1",
    "/v1/healthz",
    "/v1/readyz",
    "/v1/content/config",
    "/v1/metrics",
)
