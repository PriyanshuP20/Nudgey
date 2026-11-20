package com.littlebridge.nudgey.api.admin

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.requireAdmin
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.Serializable

@Serializable
data class AdminIdentityResponse(
    val uid: String,
    val email: String? = null,
    val roles: Set<String> = emptySet(),
)

/**
 * Dashboard-only routes. Every route resolves a real Firebase token with the
 * `admin` claim; dev auth is rejected in [requireAdmin].
 */
fun Route.adminConfigRoutes(services: AppServices) {
    route("/admin") {
        get("/me") {
            val principal = call.requireAdmin(services)
            call.respondData(
                AdminIdentityResponse(
                    uid = principal.uid,
                    email = principal.email,
                    roles = principal.roles,
                ),
            )
        }

        get("/config") {
            call.requireAdmin(services)
            call.respondData(services.adminConfig.current())
        }

        get("/config/history") {
            call.requireAdmin(services)
            val limit = call.parameters["limit"]?.toIntOrNull() ?: 50
            call.respondData(services.adminConfig.history(limit = limit))
        }

        get("/config/audit") {
            call.requireAdmin(services)
            val limit = call.parameters["limit"]?.toIntOrNull() ?: 100
            call.respondData(services.adminConfig.audit(limit = limit))
        }

        post("/config/publish") {
            val principal = call.requireAdmin(services)
            val request = call.receive<PublishConfigRequest>()
            call.respondData(services.adminConfig.publish(principal.uid, request))
        }

        post("/config/rollback") {
            val principal = call.requireAdmin(services)
            val request = call.receive<RollbackConfigRequest>()
            call.respondData(services.adminConfig.rollback(principal.uid, request))
        }
    }
}
