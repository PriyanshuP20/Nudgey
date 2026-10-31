package com.littlebridge.nudgey.api.http

import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

class ApiException(
    val status: HttpStatusCode,
    val code: String,
    override val message: String,
    val detail: String = message,
) : RuntimeException(message)

@Serializable
data class Problem(
    val type: String,
    val title: String,
    val status: Int,
    val code: String,
    val detail: String,
    val requestId: String,
)

fun badRequest(detail: String, code: String = "E-VALIDATION"): Nothing =
    throw ApiException(HttpStatusCode.BadRequest, code, "Invalid request", detail)

fun unauthorized(code: String = "E-UNAUTHENTICATED", detail: String = "Authentication required"): Nothing =
    throw ApiException(HttpStatusCode.Unauthorized, code, "Authentication required", detail)

fun forbidden(code: String = "E-FORBIDDEN", detail: String = "Forbidden"): Nothing =
    throw ApiException(HttpStatusCode.Forbidden, code, "Forbidden", detail)

fun notFound(detail: String = "Resource not found"): Nothing =
    throw ApiException(HttpStatusCode.NotFound, "E-NOT-FOUND", "Not found", detail)

fun conflict(detail: String = "Request conflicts with current state"): Nothing =
    throw ApiException(HttpStatusCode.Conflict, "E-CONFLICT", "Conflict", detail)

fun serviceUnavailable(detail: String = "Dependency unavailable"): Nothing =
    throw ApiException(HttpStatusCode.ServiceUnavailable, "E-SERVER-UNAVAILABLE", "Unavailable", detail)
