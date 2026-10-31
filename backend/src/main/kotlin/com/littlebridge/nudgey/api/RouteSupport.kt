package com.littlebridge.nudgey.api

import com.littlebridge.nudgey.api.account.UserRow
import com.littlebridge.nudgey.api.auth.AuthPrincipal
import com.littlebridge.nudgey.api.auth.requirePrincipal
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
