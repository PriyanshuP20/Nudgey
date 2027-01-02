package com.littlebridge.nudgey.api.lifecycle

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.auth.bearerTokenOrNull
import com.littlebridge.nudgey.api.auth.requirePrincipal
import com.littlebridge.nudgey.api.authUser
import com.littlebridge.nudgey.api.http.Envelope
import com.littlebridge.nudgey.api.http.Meta
import com.littlebridge.nudgey.api.http.conflict
import com.littlebridge.nudgey.api.http.enforceRate
import com.littlebridge.nudgey.api.http.requestId
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.idempotency.IdempotencyResult
import com.littlebridge.nudgey.api.util.Validation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun Route.lifecycleRoutes(services: AppServices) {
    post("/me/export") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "export", 2, 86_400)
        when (val begin = services.idempotency.begin(
            authenticated.user.id,
            call.request.headers["Idempotency-Key"],
            "export",
        )) {
            is IdempotencyResult.Existing -> call.respond(HttpStatusCode.Accepted, Envelope(begin.response, Meta(call.requestId())))
            IdempotencyResult.InProgress -> conflict("Export request is already in progress")
            is IdempotencyResult.Proceed -> {
                try {
                    val jobId = services.export.request(authenticated.user.id)
                    val response = buildJsonObject { put("jobId", jobId.toString()) }
                    services.idempotency.complete(authenticated.user.id, begin.key, response)
                    call.respond(HttpStatusCode.Accepted, Envelope(response, Meta(call.requestId())))
                } catch (t: Throwable) {
                    services.idempotency.abandon(authenticated.user.id, begin.key)
                    throw t
                }
            }
        }
    }

    get("/me/export/{jobId}") {
        val authenticated = call.authUser(services, checkRevoked = true)
        val jobId = Validation.uuid(call.parameters["jobId"], "jobId")
        call.respondData(services.export.status(authenticated.user.id, jobId))
    }

    get("/me/export/{jobId}/download") {
        val authenticated = call.authUser(services, checkRevoked = true)
        val jobId = Validation.uuid(call.parameters["jobId"], "jobId")
        val body = services.export.download(authenticated.user.id, jobId)
        call.response.header(HttpHeaders.ContentDisposition, "attachment; filename=\"nudgey-export.json\"")
        call.respondText(body, ContentType.Application.Json, HttpStatusCode.OK)
    }

    delete("/me") {
        val idToken = call.bearerTokenOrNull()
        val principal = call.requirePrincipal(services.auth, checkRevoked = true)
        Validation.uuid(call.request.headers["Idempotency-Key"], "Idempotency-Key")
        call.enforceRate(services.rateLimiter, principal.uid, "delete", 2, 86_400)
        // The deletion job row is unique per firebase_uid, so a retry returns
        // the same durable job without a separate idempotency key. The response
        // carries a job-scoped status token because deleting the Firebase user
        // also invalidates the bearer token that started this request.
        val started = services.deletion.request(principal, idToken)
        val response = buildJsonObject {
            put("jobId", started.jobId.toString())
            put("statusToken", started.statusToken)
        }
        call.respond(HttpStatusCode.Accepted, Envelope(response, Meta(call.requestId())))
    }

    get("/me/deletion/{jobId}") {
        val statusToken = call.request.headers["X-Deletion-Token"]?.takeIf { it.isNotBlank() }
        val result = if (statusToken != null) {
            val jobId = Validation.uuid(call.parameters["jobId"], "jobId")
            services.deletion.status(jobId, statusToken)
        } else {
            val principal = call.requirePrincipal(services.auth, checkRevoked = true)
            val jobId = Validation.uuid(call.parameters["jobId"], "jobId")
            services.deletion.status(principal, jobId)
        }
        call.respondData(result)
    }
}
