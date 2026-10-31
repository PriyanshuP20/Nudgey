package com.littlebridge.nudgey.api

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Nudgey API placeholder foundation (task_8 → task 9 hand-off).
 *
 * Boots the Netty engine on `0.0.0.0:$PORT` (Render Docker runtime) and
 * exposes:
 * - `/v1/healthz` — process liveness (architecture.md §12)
 * - `/v1/readyz`  — DB readiness; reports `not_configured` until task 9
 *   wires the Supabase pool + boot-time Flyway validate (§12)
 *
 * Task 9 replaces the routing/plugins here with the full §5 plugin stack
 * (Serialization, Authentication, ErrorHandling, Monitoring); the engine
 * boot and health endpoints intentionally match that target shape.
 */
fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    val appEnv = System.getenv("APP_ENV") ?: "dev"

    val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        install(ContentNegotiation) { json(json) }

        routing {
            get("/v1") {
                call.respond(
                    mapOf(
                        "service" to "nudgey-backend",
                        "api" to "v1",
                        "appEnv" to appEnv,
                    )
                )
            }

            get("/v1/healthz") {
                call.respond(HttpStatusCode.OK, HealthResponse(appEnv = appEnv))
            }

            get("/v1/readyz") {
                call.respond(
                    HttpStatusCode.ServiceUnavailable,
                    HealthResponse(appEnv = appEnv, dbState = "not_configured"),
                )
            }
        }
    }.start(wait = true)
}

@Serializable
data class HealthResponse(
    val status: String = "ok",
    val app: String = "nudgey-backend",
    val appEnv: String,
    val dbState: String = "ok",
    /** ST-09: all API instants are epoch milliseconds. */
    val epochMs: Long = System.currentTimeMillis(),
)
