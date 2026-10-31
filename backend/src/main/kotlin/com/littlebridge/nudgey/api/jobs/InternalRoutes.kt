package com.littlebridge.nudgey.api.jobs

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.http.notFound
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.http.unauthorized
import io.ktor.http.HttpHeaders
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import java.security.MessageDigest

fun Route.internalRoutes(services: AppServices) {
    post("/internal/jobs/run") {
        val expected = services.config.internalJobsToken ?: notFound()
        val supplied = call.request.headers[HttpHeaders.Authorization]
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.substringAfter(' ')
            ?.trim()
            ?: unauthorized("E-UNAUTHENTICATED", "Internal job token required")
        if (!constantTimeEquals(expected, supplied)) {
            unauthorized("E-UNAUTHENTICATED", "Internal job token is invalid")
        }
        services.resumeDurableJobs()
        val summary = services.maintenance.run()
        call.respondData(summary)
    }
}

private fun constantTimeEquals(expected: String, supplied: String): Boolean =
    MessageDigest.isEqual(expected.toByteArray(Charsets.UTF_8), supplied.toByteArray(Charsets.UTF_8))
