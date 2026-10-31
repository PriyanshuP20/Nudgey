package com.littlebridge.nudgey.core.network

import com.littlebridge.nudgey.core.common.TokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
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
): HttpClient = HttpClient(engine) {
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

    if (tokenProvider != null) {
        install(Auth) {
            bearer {
                loadTokens {
                    tokenProvider.accessToken()?.let { BearerTokens(it, "") }
                }
                refreshTokens {
                    // Only tear down auth when a session actually existed. A
                    // request made before session restore must not delete it.
                    val hadSession = tokenProvider.accessToken() != null
                    val newToken = tokenProvider.refreshAccessToken()
                    if (newToken == null) {
                        if (hadSession) tokenProvider.onAuthenticationLost()
                        null
                    } else {
                        BearerTokens(newToken, "")
                    }
                }
            }
        }
    }
}
