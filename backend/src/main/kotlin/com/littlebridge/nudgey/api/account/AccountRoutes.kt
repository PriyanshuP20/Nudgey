package com.littlebridge.nudgey.api.account

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.auth.requirePrincipal
import com.littlebridge.nudgey.api.authUser
import com.littlebridge.nudgey.api.http.Envelope
import com.littlebridge.nudgey.api.http.Meta
import com.littlebridge.nudgey.api.http.conflict
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.http.requestId
import com.littlebridge.nudgey.api.http.enforceRate as rateLimit
import com.littlebridge.nudgey.api.idempotency.IdempotencyResult
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun Route.accountRoutes(services: AppServices) {
    get("/me") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.respondData(services.account.profile(authenticated.principal))
    }

    get("/me/preferences") {
        val authenticated = call.authUser(services, checkRevoked = true)
        val (response, etag) = services.account.preferences(authenticated.principal)
        call.response.header(HttpHeaders.ETag, etag)
        if (services.account.etagMatches(call.request.headers[HttpHeaders.IfNoneMatch], response.rowVersion)) {
            call.respond(HttpStatusCode.NotModified)
            return@get
        }
        call.respondData(response, Meta(requestId = call.requestId(), etag = etag))
    }

    post("/devices") {
        val authenticated = call.authUser(services, checkRevoked = true)
        val request = call.receive<DeviceRegistrationRequest>()
        call.enforceDeviceRate(services, authenticated.user.id.toString())
        call.respondData(services.account.registerDevice(authenticated.principal, request))
    }

    patch("/devices/{clientId}") {
        val authenticated = call.authUser(services, checkRevoked = true)
        val clientId = call.parameters["clientId"] ?: return@patch call.respond(HttpStatusCode.BadRequest)
        val request = call.receive<DevicePatchRequest>()
        call.respondData(services.account.patchDevice(authenticated.principal, clientId, request))
    }

    post("/feedback") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services, authenticated.user.id.toString(), "feedback", 5, 86_400)
        when (val begin = services.idempotency.begin(
            authenticated.user.id,
            call.request.headers["Idempotency-Key"],
            "feedback",
        )) {
            is IdempotencyResult.Existing -> call.respond(HttpStatusCode.Accepted, Envelope(begin.response, Meta(call.requestId())))
            IdempotencyResult.InProgress -> conflict("Feedback request is already in progress")
            is IdempotencyResult.Proceed -> {
                try {
                    val feedbackId = services.account.submitFeedback(authenticated.user.id, call.receive<FeedbackRequest>())
                    val response = buildJsonObject { put("feedbackId", feedbackId.toString()) }
                    services.idempotency.complete(authenticated.user.id, begin.key, response)
                    call.respond(HttpStatusCode.Accepted, Envelope(response, Meta(call.requestId())))
                } catch (t: Throwable) {
                    services.idempotency.abandon(authenticated.user.id, begin.key)
                    throw t
                }
            }
        }
    }
}

private suspend fun ApplicationCall.enforceDeviceRate(services: AppServices, userId: String) {
    enforceRate(services, userId, "devices", 6, 86_400)
}

private suspend fun ApplicationCall.enforceRate(
    services: AppServices,
    userId: String,
    bucket: String,
    limit: Int,
    windowSeconds: Long,
) {
    rateLimit(services.rateLimiter, userId, bucket, limit, windowSeconds)
}
