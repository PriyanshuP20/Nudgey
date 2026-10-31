package com.littlebridge.nudgey.api.auth

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseToken
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.serviceUnavailable
import com.littlebridge.nudgey.api.http.unauthorized
import io.ktor.http.HttpHeaders
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import org.slf4j.LoggerFactory
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream

data class AuthPrincipal(
    val uid: String,
    val email: String?,
    val emailVerified: Boolean,
    val displayName: String?,
    val isAnonymous: Boolean,
)

interface TokenVerifier {
    fun verify(token: String, checkRevoked: Boolean = false): AuthPrincipal
}

class AuthService(config: AppConfig) {
    private val log = LoggerFactory.getLogger(AuthService::class.java)
    private val verifier: TokenVerifier? = buildVerifier(config)

    val configured: Boolean get() = verifier != null

    fun verify(token: String, checkRevoked: Boolean = false): AuthPrincipal =
        verifier?.verify(token, checkRevoked) ?: serviceUnavailable("Authentication is not configured")

    fun deleteAccount(uid: String) {
        when (val active = verifier) {
            is FirebaseTokenVerifier -> active.delete(uid)
            is DevTokenVerifier -> Unit
            null -> serviceUnavailable("Authentication is not configured")
        }
    }

    private fun buildVerifier(config: AppConfig): TokenVerifier? {
        val serviceAccount = config.firebaseServiceAccount
        val projectId = config.firebaseProjectId
        if (!serviceAccount.isNullOrBlank() && !projectId.isNullOrBlank()) {
            return try {
                FirebaseTokenVerifier.create(projectId, serviceAccount)
            } catch (t: Throwable) {
                log.error("Firebase Admin initialization failed: {}", t.message)
                if (config.authDevMode) DevTokenVerifier() else null
            }
        }
        if (config.authDevMode) {
            log.warn("AUTH_DEV_MODE is enabled; Firebase token verification is bypassed")
            return DevTokenVerifier()
        }
        log.warn("Firebase Admin is not configured; protected routes will return 503")
        return null
    }
}

class FirebaseTokenVerifier private constructor(
    private val auth: FirebaseAuth,
) : TokenVerifier {
    override fun verify(token: String, checkRevoked: Boolean): AuthPrincipal {
        val decoded: FirebaseToken = try {
            auth.verifyIdToken(token, checkRevoked)
        } catch (_: Exception) {
            unauthorized("E-INVALID-TOKEN", "The bearer token is invalid or expired")
        }
        val firebaseClaim = decoded.claims["firebase"] as? Map<*, *>
        val provider = firebaseClaim?.get("sign_in_provider")?.toString()
        return AuthPrincipal(
            uid = decoded.uid,
            email = decoded.email,
            emailVerified = decoded.isEmailVerified,
            displayName = decoded.name,
            isAnonymous = provider == "anonymous",
        )
    }

    fun delete(uid: String) {
        try {
            auth.deleteUser(uid)
        } catch (t: Throwable) {
            throw ApiException(
                io.ktor.http.HttpStatusCode.ServiceUnavailable,
                "E-SERVER-UNAVAILABLE",
                "Firebase deletion failed",
                "The Firebase account could not be deleted.",
            )
        }
    }

    companion object {
        fun create(projectId: String, serviceAccount: String): FirebaseTokenVerifier {
            val stream = if (serviceAccount.trimStart().startsWith("{")) {
                ByteArrayInputStream(serviceAccount.toByteArray(Charsets.UTF_8))
            } else {
                FileInputStream(File(serviceAccount))
            }
            val credentials = stream.use { GoogleCredentials.fromStream(it) }
            val app = FirebaseApp.initializeApp(
                FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setProjectId(projectId)
                    .build(),
                "nudgey-api",
            )
            return FirebaseTokenVerifier(FirebaseAuth.getInstance(app))
        }
    }
}

class DevTokenVerifier : TokenVerifier {
    override fun verify(token: String, checkRevoked: Boolean): AuthPrincipal {
        if (!token.startsWith("dev:")) {
            unauthorized("E-INVALID-TOKEN", "Dev tokens must start with dev:")
        }
        val rest = token.removePrefix("dev:")
        val anonymous = rest.startsWith("anon:")
        val value = if (anonymous) rest.removePrefix("anon:") else rest
        val parts = value.split(':', limit = 2)
        val uid = parts.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() }
            ?: unauthorized("E-INVALID-TOKEN", "Dev token must include a uid")
        val email = parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
        return AuthPrincipal(
            uid = uid,
            email = email,
            emailVerified = email != null,
            displayName = null,
            isAnonymous = anonymous,
        )
    }
}

suspend fun ApplicationCall.requirePrincipal(auth: AuthService, checkRevoked: Boolean = false): AuthPrincipal {
    val header = request.headers[HttpHeaders.Authorization]
        ?: unauthorized("E-UNAUTHENTICATED", "Authorization header is required")
    if (!header.startsWith("Bearer ", ignoreCase = true)) {
        unauthorized("E-UNAUTHENTICATED", "Authorization must use the Bearer scheme")
    }
    val token = header.substringAfter(' ').trim()
    if (token.isEmpty()) unauthorized("E-UNAUTHENTICATED", "Bearer token is empty")
    return try {
        auth.verify(token, checkRevoked)
    } catch (e: ApiException) {
        throw e
    }
}
