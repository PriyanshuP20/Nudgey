package com.littlebridge.nudgey.core.common

/** Opens external web/email content. Bound by the platform shell. */
interface UrlOpener {
    /**
     * Launches an external handler for [url].
     * Returns false when no handler could be started so callers can surface a
     * visible fallback instead of a dead end.
     */
    fun open(url: String): Boolean
}

/** Canonical external links shown inside the app. */
object AppLinks {
    const val TERMS = "https://nudgey-littlebridge-terms.web.app"
    const val PRIVACY = "https://nudgey-littlebridge-privacy.web.app"
    const val SUPPORT_EMAIL = "littlebridge.team@gmail.com"
    const val PLAY_STORE = "https://play.google.com/store/apps/details?id=com.littlebridge.nudgey"

    fun supportMailto(subject: String? = null, body: String? = null): String {
        val params = buildList {
            subject?.takeIf { it.isNotBlank() }?.let { add("subject=" + it.urlEncoded()) }
            body?.takeIf { it.isNotBlank() }?.let { add("body=" + it.urlEncoded()) }
        }
        return "mailto:$SUPPORT_EMAIL" + if (params.isEmpty()) "" else "?" + params.joinToString("&")
    }

    private fun String.urlEncoded(): String = buildString {
        for (byte in encodeToByteArray()) {
            val value = byte.toInt() and 0xFF
            val char = value.toChar()
            if (char.isLetterOrDigit() && value < 128 || char in "-._~") {
                append(char)
            } else {
                append('%')
                append(HEX[value shr 4])
                append(HEX[value and 0x0F])
            }
        }
    }

    private const val HEX = "0123456789ABCDEF"
}
