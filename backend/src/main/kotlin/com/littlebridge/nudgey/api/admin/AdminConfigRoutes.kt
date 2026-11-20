package com.littlebridge.nudgey.api.admin

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.http.enforceRate
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.requireAdmin
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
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
            call.enforceAdminRead(services, principal.uid)
            call.respondData(
                AdminIdentityResponse(
                    uid = principal.uid,
                    email = principal.email,
                    roles = principal.roles,
                ),
            )
        }

        get("/config") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            call.respondData(services.adminConfig.current())
        }

        get("/config/draft") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            call.respondData(services.adminConfig.draft())
        }

        put("/config/draft") {
            val principal = call.requireAdmin(services)
            call.enforceAdminWrite(services, principal.uid)
            val request = call.receive<SaveConfigDraftRequest>()
            call.respondData(services.adminConfig.saveDraft(principal.uid, request))
        }

        delete("/config/draft") {
            val principal = call.requireAdmin(services)
            call.enforceAdminWrite(services, principal.uid)
            call.respondData(services.adminConfig.discardDraft(principal.uid))
        }

        post("/config/preview") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            val request = call.receive<PreviewConfigRequest>()
            call.respondData(services.adminConfig.preview(request))
        }

        get("/config/history") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            val limit = call.parameters["limit"]?.toIntOrNull() ?: 50
            call.respondData(services.adminConfig.history(limit = limit))
        }

        get("/config/audit") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            val limit = call.parameters["limit"]?.toIntOrNull() ?: 100
            call.respondData(services.adminConfig.audit(limit = limit))
        }

        get("/config/revisions/{revision}") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            val revision = call.parameters["revision"]?.toIntOrNull()
                ?: return@get call.respondData(services.adminConfig.current())
            call.respondData(services.adminConfig.revision(revision))
        }

        get("/registry") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            call.respondData(services.adminConfig.registry())
        }

        put("/registry/{key}") {
            val principal = call.requireAdmin(services)
            call.enforceAdminWrite(services, principal.uid)
            val key = call.parameters["key"] ?: badRequest("key is required")
            val request = call.receive<UpsertRegistryEntryRequest>()
            call.respondData(services.adminConfig.upsertRegistry(principal.uid, key, request))
        }

        get("/roles") {
            val principal = call.requireAdmin(services)
            call.enforceAdminRead(services, principal.uid)
            call.respondData(services.adminRoles.roles())
        }

        post("/roles") {
            val principal = call.requireAdmin(services)
            call.enforceAdminWrite(services, principal.uid)
            val request = call.receive<GrantAdminRoleRequest>()
            call.respondData(services.adminRoles.grant(principal.uid, request.uid))
        }

        delete("/roles/{uid}") {
            val principal = call.requireAdmin(services)
            call.enforceAdminWrite(services, principal.uid)
            val uid = call.parameters["uid"] ?: badRequest("uid is required")
            call.respondData(services.adminRoles.revoke(principal.uid, uid))
        }

        post("/config/publish") {
            val principal = call.requireAdmin(services)
            call.enforceAdminWrite(services, principal.uid)
            val request = call.receive<PublishConfigRequest>()
            call.respondData(services.adminConfig.publish(principal.uid, request))
        }

        post("/config/rollback") {
            val principal = call.requireAdmin(services)
            call.enforceAdminWrite(services, principal.uid)
            val request = call.receive<RollbackConfigRequest>()
            call.respondData(services.adminConfig.rollback(principal.uid, request))
        }
    }
}

private suspend fun ApplicationCall.enforceAdminRead(services: AppServices, uid: String) {
    enforceRate(services.rateLimiter, uid, "admin-read", 120, 60)
}

private suspend fun ApplicationCall.enforceAdminWrite(services: AppServices, uid: String) {
    enforceRate(services.rateLimiter, uid, "admin-write", 30, 60)
}
