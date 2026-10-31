package com.littlebridge.nudgey.api.http

import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.createApplicationPlugin
import io.ktor.util.AttributeKey
import java.util.UUID

val RequestIdKey = AttributeKey<String>("nudgey.requestId")

val RequestIdPlugin = createApplicationPlugin("NudgeyRequestId") {
    onCall { call ->
        val supplied = call.request.headers["X-Request-Id"]
            ?.takeIf { it.length in 1..128 && it.all { ch -> ch.isLetterOrDigit() || ch in "-_.:" } }
        val id = supplied ?: UUID.randomUUID().toString()
        call.attributes.put(RequestIdKey, id)
        call.response.headers.append("X-Request-Id", id)
    }
}

fun ApplicationCall.requestId(): String = attributes.getOrNull(RequestIdKey) ?: "-"
