package com.littlebridge.samplecodebase.core.auth

import okio.ByteString.Companion.encodeUtf8

/** Helpers for producing non-PII identifiers that are safe to send to analytics. */
object AuthIds {
    /** Stable opaque id derived from an email (never send the raw email itself). */
    fun opaque(email: String): String =
        email.trim().lowercase().encodeUtf8().sha256().hex().take(16)
}
