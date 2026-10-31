package com.littlebridge.nudgey.api.http

import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond
import kotlinx.serialization.Serializable

@Serializable
data class Meta(
    val requestId: String? = null,
    val nextCursor: String? = null,
    val appliedLimit: Int? = null,
    val retentionFloorEpochMillis: Long? = null,
    val schemaVersion: Int? = null,
    val revision: Int? = null,
    val etag: String? = null,
)

@Serializable
data class Envelope<T>(
    val data: T,
    val meta: Meta? = null,
)

@Serializable
data class DataOnly<T>(
    val data: T,
)

suspend inline fun <reified T> ApplicationCall.respondData(data: T, meta: Meta? = null) {
    respond(Envelope(data = data, meta = meta ?: Meta(requestId = requestId())))
}

@Serializable
data class EmptyResponse(val ok: Boolean = true)
