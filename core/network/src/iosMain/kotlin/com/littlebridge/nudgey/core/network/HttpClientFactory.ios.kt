package com.littlebridge.nudgey.core.network

import com.littlebridge.nudgey.core.common.TokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

/** iOS provider using the Darwin engine. Bound by the iOS app shell. */
class IosHttpClientProvider : HttpClientProvider {
    override fun create(enableLogging: Boolean, tokenProvider: TokenProvider?): HttpClient =
        createHttpClient(Darwin, tokenProvider, enableLogging)
}
