package com.littlebridge.nudgey.api

import com.littlebridge.nudgey.api.account.UserRow
import com.littlebridge.nudgey.api.auth.AuthPrincipal
import com.littlebridge.nudgey.api.auth.requirePrincipal
import com.littlebridge.nudgey.api.http.forbidden
import io.ktor.server.application.ApplicationCall

data class AuthenticatedUser(
    val principal: AuthPrincipal,
    val user: UserRow,
)

suspend fun ApplicationCall.authUser(services: AppServices, checkRevoked: Boolean = false): AuthenticatedUser {
    val principal = requirePrincipal(services.auth, checkRevoked)
    val user = services.account.resolveActiveUser(principal)
    return AuthenticatedUser(principal, user)
}

/**
 * Administrator guard. Dev auth is rejected outright: admin access must be
 * verified against a real Firebase token with the `admin` custom claim.
 */
suspend fun ApplicationCall.requireAdmin(services: AppServices): AuthPrincipal {
    if (services.config.authDevMode) {
        forbidden("E-ADMIN-DEV-MODE", "Administrator routes are disabled when AUTH_DEV_MODE is enabled")
    }
    val principal = requirePrincipal(services.auth, checkRevoked = true)
    if ("admin" !in principal.roles) {
        forbidden("E-ADMIN-REQUIRED", "Administrator role is required")
    }
    return principal
}
