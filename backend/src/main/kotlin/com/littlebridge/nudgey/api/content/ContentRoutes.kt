package com.littlebridge.nudgey.api.content

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.http.Meta
import com.littlebridge.nudgey.api.http.requestId
import com.littlebridge.nudgey.api.http.respondData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

fun Route.contentRoutes(services: AppServices) {
    get("/bootstrap") {
        call.respondData(services.content.bootstrap())
    }

    get("/content/activities") {
        val (response, etag) = services.content.activities(
            category = call.request.queryParameters["category"],
            energy = call.request.queryParameters["energy"],
            durationBand = call.request.queryParameters["durationBand"],
        )
        call.respondContent(response, etag, services)
    }

    get("/content/missions") {
        val (response, etag) = services.content.missions()
        call.respondContent(response, etag, services)
    }

    get("/content/quotes") {
        val (response, etag) = services.content.quotes()
        call.respondContent(response, etag, services)
    }

    get("/content/reminder-templates") {
        val (response, etag) = services.content.reminderTemplates()
        call.respondContent(response, etag, services)
    }

    get("/content/config") {
        val (response, etag) = services.content.config()
        call.response.header(HttpHeaders.ETag, etag)
        if (services.content.etagMatches(call.request.headers[HttpHeaders.IfNoneMatch], etag)) {
            call.respond(HttpStatusCode.NotModified)
            return@get
        }
        call.respondData(
            response,
            Meta(
                requestId = call.requestId(),
                revision = response["revision"]?.jsonPrimitive?.intOrNull,
                schemaVersion = response["schemaVersion"]?.jsonPrimitive?.intOrNull ?: 1,
                etag = etag,
            ),
        )
    }
}

private suspend fun io.ktor.server.application.ApplicationCall.respondContent(
    body: ContentListResponse,
    etag: String,
    services: AppServices,
) {
    response.headers.append(HttpHeaders.ETag, etag)
    if (services.content.etagMatches(request.headers[HttpHeaders.IfNoneMatch], etag)) {
        respond(HttpStatusCode.NotModified)
        return
    }
    respondData(body, com.littlebridge.nudgey.api.http.Meta(requestId = requestId(), revision = body.revision, etag = etag))
}
