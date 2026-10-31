package com.littlebridge.nudgey.core.network

import okhttp3.Interceptor

/**
 * Android-only HTTP tooling seam (e.g. in-app inspectors). The Android app
 * shell supplies the implementation; other platforms never touch this type.
 * The default binding keeps production clients untouched — note that the
 * release app binds a no-op Chucker variant with an identical API, so tooling
 * stays absent from release but the wiring code compiles unchanged.
 */
interface OkHttpTooling {
    /**
     * Interceptors attached to the *network* layer of the OkHttp client, so
     * tooling observes wire headers added by OkHttp itself (Content-Length,
     * Accept-Encoding, …) and every engine-internal retry.
     */
    fun networkInterceptors(): List<Interceptor>
}

/** Default: no tooling attached. */
object NoOpOkHttpTooling : OkHttpTooling {
    override fun networkInterceptors(): List<Interceptor> = emptyList()
}
