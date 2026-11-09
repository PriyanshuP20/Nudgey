package com.littlebridge.nudgey.core.common

/** Opens external web/email content. Bound by the platform shell. */
interface UrlOpener {
    fun open(url: String)
}

/** Canonical external links shown inside the app. */
object AppLinks {
    const val TERMS = "https://nudgey-littlebridge-terms.web.app"
    const val PRIVACY = "https://nudgey-littlebridge-privacy.web.app"
    const val SUPPORT_EMAIL = "littlebridge.team@gmail.com"
    const val PLAY_STORE = "https://play.google.com/store/apps/details?id=com.littlebridge.nudgey"

    fun supportMailto(): String = "mailto:$SUPPORT_EMAIL"
}
