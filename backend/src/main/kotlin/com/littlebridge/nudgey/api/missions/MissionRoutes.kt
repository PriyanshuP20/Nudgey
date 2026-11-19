package com.littlebridge.nudgey.api.missions

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.authUser
import com.littlebridge.nudgey.api.http.Envelope
import com.littlebridge.nudgey.api.http.Meta
import com.littlebridge.nudgey.api.http.conflict
import com.littlebridge.nudgey.api.http.enforceRate
import com.littlebridge.nudgey.api.http.requestId
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.idempotency.IdempotencyResult
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun Route.missionRoutes(services: AppServices) {
    post("/missions/{missionId}/claim") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "claims", 10, 3_600)
        val missionId = call.parameters["missionId"] ?: return@post call.respond(HttpStatusCode.BadRequest)
        when (val begin = services.idempotency.begin(
            authenticated.user.id,
            call.request.headers["Idempotency-Key"],
            "claim",
        )) {
            is IdempotencyResult.Existing -> call.respond(HttpStatusCode.OK, Envelope(begin.response, Meta(call.requestId())))
            IdempotencyResult.InProgress -> conflict("Claim request is already in progress")
            is IdempotencyResult.Proceed -> {
                try {
                    val request = call.receive<ClaimRequest>()
                    val outcome = services.mission.claim(
                        userId = authenticated.user.id,
                        missionId = missionId,
                        occurredAtEpochMillis = request.occurredAtEpochMillis,
                        timezone = request.timezone,
                    )
                    val response = buildJsonObject {
                        put("status", outcome.status)
                        if (outcome.reason != null) put("reason", outcome.reason)
                        if (outcome.xpDelta != null) put("xpDelta", outcome.xpDelta)
                        put("balance", outcome.balance)
                        put("missionId", outcome.missionId)
                        put("periodKey", outcome.periodKey)
                    }
                    services.idempotency.complete(authenticated.user.id, begin.key, response)
                    call.respond(HttpStatusCode.OK, Envelope(response, Meta(call.requestId())))
                } catch (t: Throwable) {
                    services.idempotency.abandon(authenticated.user.id, begin.key)
                    throw t
                }
            }
        }
    }

    get("/rewards/balance") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "balance", 120, 60)
        call.respondData(services.mission.balance(authenticated.user.id))
    }

    get("/progress") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "progress", 30, 60)
        call.respondData(services.progress.progress(authenticated.user.id, call.request.queryParameters["timezone"]))
    }
}
