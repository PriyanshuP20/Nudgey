package com.littlebridge.nudgey.core.network

import com.littlebridge.nudgey.core.common.TokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.header
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.json.Json

/**
 * Provides a fully configured [HttpClient]. Each platform supplies its own
 * implementation (OkHttp on Android, Darwin on iOS) through DI — no expect/actual.
 */
interface HttpClientProvider {
    fun create(enableLogging: Boolean, tokenProvider: TokenProvider?): HttpClient
}

/**
 * Shared client configuration:
 * - Bearer auth + automatic token refresh (and auto-logout when refresh fails)
 * - Retry with exponential backoff for transient/server failures
 *
 * [engineConfig] lets platform callers touch engine-specific settings
 * (e.g. OkHttp interceptors) without bypassing the shared plugins below.
 */
fun <TEngineConfig : HttpClientEngineConfig> createHttpClient(
    engine: HttpClientEngineFactory<TEngineConfig>,
    tokenProvider: TokenProvider?,
    enableLogging: Boolean,
    engineConfig: HttpClientConfig<TEngineConfig>.() -> Unit = {},
): HttpClient {
    val client = HttpClient(engine) {
        expectSuccess = true

        engineConfig()

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = true
                },
            )
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
        }

        install(HttpRequestRetry) {
            retryOnServerErrors(maxRetries = 3)
            exponentialDelay()
            retryOnExceptionIf { _, cause -> cause is IOException }
        }

        if (enableLogging) {
            install(Logging) {
                level = LogLevel.INFO
            }
        }
    }

    if (tokenProvider != null) {
        // Read the token per request instead of using Ktor's bearer cache: a
        // cache survives an account switch and would keep sending the previous
        // user's token until a 401, causing cross-account reads/writes.
        client.plugin(HttpSend).intercept { request ->
            request.headers.remove(HttpHeaders.Authorization)
            tokenProvider.accessToken()
                ?.takeIf { it.isNotBlank() }
                ?.let { request.header(HttpHeaders.Authorization, "Bearer $it") }

            var call = execute(request)
            if (call.response.status == HttpStatusCode.Unauthorized) {
                val hadSession = tokenProvider.accessToken() != null
                val newToken = tokenProvider.refreshAccessToken()
                if (newToken != null) {
                    request.headers.remove(HttpHeaders.Authorization)
                    request.header(HttpHeaders.Authorization, "Bearer $newToken")
                    call = execute(request)
                } else if (hadSession) {
                    tokenProvider.onAuthenticationLost()
                }
            }
            call
        }
    }

    return client
}
