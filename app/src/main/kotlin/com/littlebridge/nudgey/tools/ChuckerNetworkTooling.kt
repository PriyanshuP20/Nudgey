package com.littlebridge.nudgey.tools

import android.content.Context
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.chuckerteam.chucker.api.RetentionManager
import com.littlebridge.nudgey.core.network.OkHttpTooling
import okhttp3.Interceptor

/**
 * [OkHttpTooling] backed by Chucker — in-app HTTP(S) inspector
 * (notification tap opens the traffic list).
 *
 * Variants: debug builds bundle the real `library` artifact
 * (`debugImplementation`); release bundles `library-no-op`, which exposes the
 * exact same API with inert behavior — so this class compiles in both
 * variants and Chucker leaves zero traces in release APKs.
 *
 * Auth and cookie headers are redacted by default; inspect tokens through the
 * backend/debug logs only when explicitly required. Collected data is stored
 * on-device for a week, not uploaded anywhere.
 */
class ChuckerNetworkTooling(context: Context) : OkHttpTooling {

    private val interceptor = ChuckerInterceptor.Builder(context)
        .collector(
            ChuckerCollector(
                context = context,
                showNotification = true,
                retentionPeriod = RetentionManager.Period.ONE_WEEK,
            ),
        )
        .maxContentLength(250_000L)
        .alwaysReadResponseBody(true)
        .redactHeaders("Authorization", "Cookie", "Set-Cookie")
        .build()

    override fun networkInterceptors(): List<Interceptor> = listOf(interceptor)
}
