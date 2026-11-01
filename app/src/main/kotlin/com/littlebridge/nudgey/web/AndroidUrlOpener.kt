package com.littlebridge.nudgey.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.littlebridge.nudgey.feature.auth.UrlOpener

/**
 * [UrlOpener] backed by a VIEW intent to the system browser. Fails silently
 * when no browser is available — legal links must never crash the app.
 */
class AndroidUrlOpener(context: Context) : UrlOpener {

    private val appContext = context.applicationContext

    override fun open(url: String) {
        runCatching {
            appContext.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
