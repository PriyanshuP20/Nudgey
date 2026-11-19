package com.littlebridge.nudgey.api.util

import com.littlebridge.nudgey.api.http.badRequest
import java.util.UUID

object Validation {
    private val uuid = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    private val sessionIdPattern = Regex("^[A-Za-z0-9._:-]{1,128}$")
    private val semver = Regex("^[0-9]+\\.[0-9]+\\.[0-9]+([+-][0-9A-Za-z.-]+)?$")
    private val locale = Regex("^[A-Za-z]{2,3}(-[A-Za-z0-9]{2,8})*$")

    fun uuid(raw: String?, field: String = "id"): UUID {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: badRequest("$field is required")
        if (!uuid.matches(value)) badRequest("$field must be a UUID")
        return UUID.fromString(value)
    }

    /** Session ids are client-generated and opaque; UUIDs are not required. */
    fun sessionId(raw: String?, field: String = "sessionId"): String {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: badRequest("$field is required")
        if (!sessionIdPattern.matches(value)) badRequest("$field is invalid")
        return value
    }

    /**
     * The database stores session ids as UUIDs. Keep client ids opaque by
     * mapping legacy ids to a stable name-based UUID; real UUIDs pass through.
     */
    fun sessionUuid(sessionId: String): UUID =
        if (uuid.matches(sessionId)) {
            UUID.fromString(sessionId)
        } else {
            UUID.nameUUIDFromBytes("nudgey-session:$sessionId".toByteArray(Charsets.UTF_8))
        }

    fun semver(raw: String?): String {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: badRequest("appVersion is required")
        if (value.length > 32 || !semver.matches(value)) badRequest("appVersion must be semver")
        return value
    }

    fun locale(raw: String?): String {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: badRequest("locale is required")
        if (value.length > 35 || !locale.matches(value)) badRequest("locale must be BCP-47")
        return value
    }

    fun timezone(raw: String?): String {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: badRequest("timezone is required")
        if (value.length > 64) badRequest("timezone is too long")
        ApiTime.zone(value)
        return value
    }

    fun displayName(raw: String?): String? {
        val value = raw?.trim()
        if (value.isNullOrEmpty()) return null
        if (value.length > 80) badRequest("displayName must be at most 80 characters")
        if (value.any { it.isISOControl() }) badRequest("displayName contains invalid characters")
        return value
    }

    fun deviceModel(raw: String?): String? {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (value.length > 100) badRequest("deviceModel must be at most 100 characters")
        return value
    }

    fun pageLimit(raw: String?, default: Int, max: Int): Int {
        val value = raw?.toIntOrNull() ?: default
        if (value < 1) badRequest("limit must be positive")
        return value.coerceAtMost(max)
    }

    fun cursor(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0
        return raw.toLongOrNull()?.takeIf { it >= 0 } ?: badRequest("cursor is invalid")
    }
}
