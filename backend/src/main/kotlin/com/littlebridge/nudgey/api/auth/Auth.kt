package com.littlebridge.nudgey.api.auth

import com.google.auth.oauth2.AccessToken
import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseToken
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.apiJson
import com.littlebridge.nudgey.api.http.serviceUnavailable
import com.littlebridge.nudgey.api.http.unauthorized
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import org.slf4j.LoggerFactory
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.Base64
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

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

    fun verify(token: String, checkRevoked: Boolean = false): AuthPrincipal {
        val principal = verifier?.verify(token, checkRevoked)
            ?: serviceUnavailable("Authentication is not configured")
        if (principal.isAnonymous) {
            throw ApiException(
                HttpStatusCode.Forbidden,
                "E-GUEST-LOCAL-ONLY",
                "Guest mode is local-only",
                "Create an account to use cloud features.",
            )
        }
        return principal
    }

    fun deleteAccount(uid: String, idToken: String?) {
        when (val active = verifier) {
            is FirebaseTokenVerifier -> active.delete(uid, idToken)
            is DevTokenVerifier -> active.delete(uid)
            null -> serviceUnavailable("Authentication is not configured")
        }
    }

    private fun buildVerifier(config: AppConfig): TokenVerifier? {
        val projectId = config.firebaseProjectId
        val serviceAccount = config.firebaseServiceAccount
        val webApiKey = config.firebaseWebApiKey
        if (!projectId.isNullOrBlank()) {
            if (!serviceAccount.isNullOrBlank()) {
                try {
                    log.info("Firebase Admin verification enabled with a service account")
                    return FirebaseTokenVerifier.create(projectId, serviceAccount, webApiKey)
                } catch (t: Throwable) {
                    log.error("Firebase Admin service-account initialization failed: {}", t.message)
                }
            }
            if (!webApiKey.isNullOrBlank()) {
                try {
                    log.info("Firebase verification enabled with public-key mode + REST revocation/deletion")
                    return FirebaseTokenVerifier.create(projectId, null, webApiKey)
                } catch (t: Throwable) {
                    log.error("Firebase public-key verifier initialization failed: {}", t.message)
                }
            }
        }
        if (config.authDevMode) {
            check(config.appEnv == "dev" || config.appEnv == "test") {
                "AUTH_DEV_MODE is only allowed when APP_ENV=dev"
            }
            log.warn("AUTH_DEV_MODE is enabled; Firebase token verification is bypassed")
            return DevTokenVerifier()
        }
        log.warn("Firebase Admin is not configured; protected routes will return 503")
        return null
    }
}

class FirebaseTokenVerifier private constructor(
    private val auth: FirebaseAuth,
    private val rest: FirebaseRestClient?,
    private val canManageAccounts: Boolean,
) : TokenVerifier {
    override fun verify(token: String, checkRevoked: Boolean): AuthPrincipal {
        val decoded: FirebaseToken = try {
            if (checkRevoked && !canManageAccounts) {
                auth.verifyIdToken(token, false)
            } else {
                auth.verifyIdToken(token, checkRevoked)
            }
        } catch (_: Exception) {
            unauthorized("E-INVALID-TOKEN", "The bearer token is invalid or expired")
        }
        if (checkRevoked && !canManageAccounts) {
            rest?.ensureNotRevoked(token)
                ?: serviceUnavailable("Token revocation checking is not configured")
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

    fun delete(uid: String, idToken: String?) {
        if (canManageAccounts) {
            try {
                auth.deleteUser(uid)
                return
            } catch (e: FirebaseAuthException) {
                if (e.authErrorCode == com.google.firebase.auth.AuthErrorCode.USER_NOT_FOUND) return
                throw ApiException(
                    io.ktor.http.HttpStatusCode.ServiceUnavailable,
                    "E-SERVER-UNAVAILABLE",
                    "Firebase deletion failed",
                    "The Firebase account could not be deleted.",
                )
            } catch (t: Throwable) {
                throw ApiException(
                    io.ktor.http.HttpStatusCode.ServiceUnavailable,
                    "E-SERVER-UNAVAILABLE",
                    "Firebase deletion failed",
                    "The Firebase account could not be deleted.",
                )
            }
        }
        if (idToken.isNullOrBlank() || rest == null) {
            serviceUnavailable("Account deletion requires a Firebase service account or a valid ID token")
        }
        rest.deleteAccount(idToken)
    }

    companion object {
        fun create(projectId: String, serviceAccount: String?, webApiKey: String?): FirebaseTokenVerifier {
            val credentials = if (!serviceAccount.isNullOrBlank()) {
                val stream = if (serviceAccount.trimStart().startsWith("{")) {
                    ByteArrayInputStream(serviceAccount.toByteArray(Charsets.UTF_8))
                } else {
                    FileInputStream(File(serviceAccount))
                }
                stream.use { GoogleCredentials.fromStream(it) }
            } else {
                // Verification only needs Google's public signing keys; an
                // anonymous credential object is sufficient for the Admin SDK
                // to initialize. Account management uses the REST fallback.
                GoogleCredentials.create(AccessToken("", Date(Long.MAX_VALUE)))
            }
            val app = FirebaseApp.initializeApp(
                FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setProjectId(projectId)
                    .build(),
                "nudgey-api",
            )
            val rest = if (serviceAccount.isNullOrBlank() && !webApiKey.isNullOrBlank()) {
                FirebaseRestClient(webApiKey)
            } else {
                null
            }
            return FirebaseTokenVerifier(
                auth = FirebaseAuth.getInstance(app),
                rest = rest,
                canManageAccounts = !serviceAccount.isNullOrBlank(),
            )
        }
    }
}

/**
 * Firebase Identity Toolkit fallback for the two Admin operations we need
 * without a service account: revocation checking and deleting the caller's
 * own account using their still-valid ID token. The Web API key is public
 * client configuration, not a secret.
 */
class FirebaseRestClient(private val apiKey: String) {
    private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()

    fun ensureNotRevoked(idToken: String) {
        val authTime = jwtAuthTime(idToken)
            ?: unauthorized("E-INVALID-TOKEN", "The bearer token has no auth_time")
        val user = lookup(idToken)
            ?: unauthorized("E-INVALID-TOKEN", "The Firebase user no longer exists")
        if (user.disabled) unauthorized("E-INVALID-TOKEN", "The Firebase user is disabled")
        if (user.validSince > authTime) {
            unauthorized("E-INVALID-TOKEN", "The bearer token has been revoked")
        }
    }

    fun deleteAccount(idToken: String) {
        val body = buildJsonObject { put("idToken", idToken) }.toString()
        val (status, response) = post("accounts:delete", body)
        if (status in 200..299) return
        val error = errorMessage(response)
        if (error == "USER_NOT_FOUND") return
        if (error in setOf("INVALID_ID_TOKEN", "TOKEN_EXPIRED", "USER_DISABLED")) {
            unauthorized("E-INVALID-TOKEN", "The bearer token is no longer valid")
        }
        serviceUnavailable("Firebase account deletion failed")
    }

    private fun lookup(idToken: String): LookupUser? {
        val body = buildJsonObject { put("idToken", idToken) }.toString()
        val (status, response) = post("accounts:lookup", body)
        if (status !in 200..299) {
            if (status == 400) unauthorized("E-INVALID-TOKEN", "The bearer token is invalid or expired")
            serviceUnavailable("Firebase user lookup failed")
        }
        val root = runCatching { apiJson.parseToJsonElement(response).jsonObject }.getOrNull()
            ?: return null
        val user = root["users"]?.jsonArray?.firstOrNull()?.jsonObject ?: return null
        return LookupUser(
            disabled = user["disabled"]?.jsonPrimitive?.booleanOrNull ?: false,
            validSince = user["validSince"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0,
        )
    }

    private fun jwtAuthTime(token: String): Long? {
        return runCatching {
            val payload = token.split('.')[1]
            val decoded = String(Base64.getUrlDecoder().decode(payload), Charsets.UTF_8)
            val obj = apiJson.parseToJsonElement(decoded).jsonObject
            obj["auth_time"]?.jsonPrimitive?.longOrNull
        }.getOrNull()
    }

    private fun post(path: String, body: String): Pair<Int, String> {
        val request = HttpRequest.newBuilder()
            .uri(URI.create("https://identitytoolkit.googleapis.com/v1/$path?key=$apiKey"))
            .timeout(Duration.ofSeconds(20))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return response.statusCode() to response.body()
    }

    private fun errorMessage(body: String): String? =
        runCatching {
            apiJson.parseToJsonElement(body).jsonObject["error"]?.jsonObject
                ?.get("message")?.jsonPrimitive?.content
        }.getOrNull()

    private data class LookupUser(val disabled: Boolean, val validSince: Long)
}

class DevTokenVerifier : TokenVerifier {
    private val deletedUids = ConcurrentHashMap.newKeySet<String>()

    /** Mirrors Firebase: a deleted account's token can no longer authenticate. */
    fun delete(uid: String) {
        deletedUids.add(uid)
    }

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
        if (uid in deletedUids) {
            unauthorized("E-INVALID-TOKEN", "The bearer token is invalid or expired")
        }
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

fun ApplicationCall.bearerTokenOrNull(): String? {
    val header = request.headers[HttpHeaders.Authorization] ?: return null
    if (!header.startsWith("Bearer ", ignoreCase = true)) return null
    return header.substringAfter(' ').trim().takeIf { it.isNotEmpty() }
}

suspend fun ApplicationCall.requirePrincipal(auth: AuthService, checkRevoked: Boolean = false): AuthPrincipal {
    val token = bearerTokenOrNull()
        ?: unauthorized("E-UNAUTHENTICATED", "A Bearer token is required")
    return auth.verify(token, checkRevoked)
}
