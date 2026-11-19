package com.littlebridge.nudgey.api.notifications

import com.littlebridge.nudgey.api.AppServices
import com.littlebridge.nudgey.api.authUser
import com.littlebridge.nudgey.api.http.Envelope
import com.littlebridge.nudgey.api.http.Meta
import com.littlebridge.nudgey.api.http.enforceRate
import com.littlebridge.nudgey.api.http.forbidden
import com.littlebridge.nudgey.api.http.requestId
import com.littlebridge.nudgey.api.http.respondData
import com.littlebridge.nudgey.api.util.Validation
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post

fun Route.notificationRoutes(services: AppServices) {
    get("/notifications") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "notifications", 120, 60)
        val limit = Validation.pageLimit(call.request.queryParameters["limit"], default = 50, max = 50)
        val page = services.notifications.list(
            authenticated.user.id,
            call.request.queryParameters["cursor"],
            limit,
        )
        call.respondData(
            NotificationListResponse(page.items),
            Meta(
                requestId = call.requestId(),
                nextCursor = page.nextCursor,
                appliedLimit = limit,
            ),
        )
    }

    post("/notifications/test") {
        if (services.config.appEnv != "dev") forbidden("Test notifications are dev-only")
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "notification-test", 5, 86_400)
        val response = services.notifications.sendTest(authenticated.user.id)
        call.respond(HttpStatusCode.Accepted, Envelope(response, Meta(call.requestId())))
    }

    post("/notifications/{notificationId}/read") {
        val authenticated = call.authUser(services, checkRevoked = true)
        call.enforceRate(services.rateLimiter, authenticated.user.id.toString(), "notification-read", 120, 60)
        val response = services.notifications.markRead(
            authenticated.user.id,
            call.parameters["notificationId"],
        )
        call.respond(HttpStatusCode.Accepted, Envelope(response, Meta(call.requestId())))
    }
}
