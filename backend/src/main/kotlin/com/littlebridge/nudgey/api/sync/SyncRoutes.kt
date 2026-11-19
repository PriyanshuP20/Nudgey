package com.littlebridge.nudgey.api.sync

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.authUser
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.Envelope
import com.littlebridge.nudgey.api.http.Meta
import com.littlebridge.nudgey.api.http.apiJson
import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.http.enforceRate
import com.littlebridge.nudgey.api.http.notFound
import com.littlebridge.nudgey.api.http.requestId
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.util.Validation
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveText
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun Route.syncRoutes(services: AppServices) {
    post("/sync/push") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "sync-push", 30, 60)
        val raw = call.receiveText()
        if (raw.toByteArray(Charsets.UTF_8).size > 512 * 1024) {
            throw ApiException(HttpStatusCode.PayloadTooLarge, "E-PAYLOAD-TOO-LARGE", "Payload too large", "Split the batch below 512 KB.")
        }
        val request = try {
            apiJson.decodeFromString(PushRequest.serializer(), raw)
        } catch (_: Exception) {
            badRequest("Request body is not a valid sync batch")
        }
        if (request.operations.size > 100) {
            throw ApiException(HttpStatusCode.PayloadTooLarge, "E-PAYLOAD-TOO-LARGE", "Payload too large", "At most 100 operations per batch.")
        }
        val results = services.sync.push(authenticated.user.id, request.operations)
        call.respondData(PushResponseData(results))
    }

    get("/sync/pull") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "sync-pull", 30, 60)
        val cursor = Validation.cursor(call.request.queryParameters["cursor"])
        val limit = Validation.pageLimit(call.request.queryParameters["limit"], default = 50, max = 50)
        val page = services.sync.pull(authenticated.user.id, cursor, limit)
        call.respond(
            Envelope(
                page.data,
                Meta(
                    requestId = call.requestId(),
                    nextCursor = page.nextCursor,
                    appliedLimit = page.appliedLimit,
                    retentionFloorEpochMillis = page.retentionFloorEpochMillis,
                    schemaVersion = 1,
                ),
            ),
        )
    }

    get("/sync/outbox-status") {
        if (services.config.appEnv != "dev") notFound()
        val authenticated = call.authUser(services, checkRevoked = true)
        call.respondData(
            buildJsonObject {
                put("mode", "client-side")
                put("userId", authenticated.user.id.toString())
                put("note", "The outbox is local to the device; this endpoint is a dev-only diagnostic.")
            },
        )
    }
}
