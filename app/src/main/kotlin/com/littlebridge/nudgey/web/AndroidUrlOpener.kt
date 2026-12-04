package com.littlebridge.nudgey.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.littlebridge.nudgey.core.common.UrlOpener

/**
 * [UrlOpener] backed by a VIEW intent. Web links go straight to the browser;
 * mailto links offer a chooser so users can pick their mail app. No handler
 * means [open] returns false (never a crash) so callers can show a fallback.
 */
class AndroidUrlOpener(context: Context) : UrlOpener {

    private val appContext = context.applicationContext

    override fun open(url: String): Boolean {
        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val intent = if (url.startsWith("mailto:", ignoreCase = true)) {
            Intent.createChooser(viewIntent, null)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            viewIntent
        }
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
