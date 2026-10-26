package com.littlebridge.samplecodebase.core.network

import com.littlebridge.samplecodebase.core.common.TokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

/** Android provider using the OkHttp engine. Bound by the Android app shell. */
class AndroidHttpClientProvider : HttpClientProvider {
    override fun create(enableLogging: Boolean, tokenProvider: TokenProvider?): HttpClient =
        createHttpClient(OkHttp, tokenProvider, enableLogging)
}
