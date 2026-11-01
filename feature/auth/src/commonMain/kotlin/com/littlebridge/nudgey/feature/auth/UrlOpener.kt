package com.littlebridge.nudgey.feature.auth

/**
 * Opens external web content (legal docs, help pages). Each platform supplies
 * its own implementation through DI — the Android app shell binds a browser
 * intent; other platforms bind their own.
 */
interface UrlOpener {
    fun open(url: String)
}

/** Public legal documents, hosted on Firebase Hosting. */
object LegalUrls {
    const val TERMS = "https://nudgey-littlebridge-terms.web.app"
    const val PRIVACY = "https://nudgey-littlebridge-privacy.web.app"
}
