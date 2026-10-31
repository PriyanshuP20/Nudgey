package com.littlebridge.nudgey.core.network

import com.littlebridge.nudgey.core.common.TokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

/** Android provider using the OkHttp engine. Bound by the Android app shell. */
class AndroidHttpClientProvider(
    private val tooling: OkHttpTooling = NoOpOkHttpTooling,
) : HttpClientProvider {
    override fun create(enableLogging: Boolean, tokenProvider: TokenProvider?): HttpClient =
        createHttpClient(OkHttp, tokenProvider, enableLogging) {
            // Debug tooling (Chucker) rides the network layer to see wire
            // headers OkHttp adds and every engine-internal retry.
            engine {
                config {
                    tooling.networkInterceptors().forEach { addNetworkInterceptor(it) }
                }
            }
        }
}
