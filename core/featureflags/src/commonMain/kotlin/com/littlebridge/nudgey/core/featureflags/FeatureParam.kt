package com.littlebridge.nudgey.core.featureflags

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

/**
 * A typed, registered configuration parameter. Availability flags answer
 * "is this capability on?"; parameters answer "how should it behave?".
 *
 * Every parameter has a safe compile-time default. Remote values are validated
 * before they are cached or exposed; invalid values fall back to the default.
 */
sealed class FeatureParam<T>(
    val key: String,
    val defaultValue: T,
    val description: String,
) {
    abstract fun parse(element: JsonElement): T?

    abstract fun encode(value: T): JsonElement

    open fun isValid(value: T): Boolean = true

    /** Type-erased validation for registry lookups (star-projected params). */
    @Suppress("UNCHECKED_CAST")
    fun isValidElement(element: JsonElement): Boolean {
        val parsed = parse(element) ?: return false
        return isValid(parsed as T)
    }
}

class BoolParam(
    key: String,
    defaultValue: Boolean,
    description: String,
) : FeatureParam<Boolean>(key, defaultValue, description) {
    override fun parse(element: JsonElement): Boolean? =
        (element as? JsonPrimitive)?.booleanOrNull

    override fun encode(value: Boolean): JsonElement = JsonPrimitive(value)
}

class IntParam(
    key: String,
    defaultValue: Int,
    val min: Int,
    val max: Int,
    description: String,
) : FeatureParam<Int>(key, defaultValue, description) {
    init {
        require(min <= max) { "$key: min must be <= max" }
        require(defaultValue in min..max) { "$key: default must be within $min..$max" }
    }

    override fun parse(element: JsonElement): Int? =
        (element as? JsonPrimitive)?.intOrNull

    override fun encode(value: Int): JsonElement = JsonPrimitive(value)

    override fun isValid(value: Int): Boolean = value in min..max
}

class LongParam(
    key: String,
    defaultValue: Long,
    val min: Long,
    val max: Long,
    description: String,
) : FeatureParam<Long>(key, defaultValue, description) {
    init {
        require(min <= max) { "$key: min must be <= max" }
        require(defaultValue in min..max) { "$key: default must be within $min..$max" }
    }

    override fun parse(element: JsonElement): Long? =
        (element as? JsonPrimitive)?.longOrNull

    override fun encode(value: Long): JsonElement = JsonPrimitive(value)

    override fun isValid(value: Long): Boolean = value in min..max
}

class DoubleParam(
    key: String,
    defaultValue: Double,
    val min: Double,
    val max: Double,
    description: String,
) : FeatureParam<Double>(key, defaultValue, description) {
    init {
        require(min <= max) { "$key: min must be <= max" }
        require(defaultValue in min..max) { "$key: default must be within $min..$max" }
    }

    override fun parse(element: JsonElement): Double? =
        (element as? JsonPrimitive)?.doubleOrNull

    override fun encode(value: Double): JsonElement = JsonPrimitive(value)

    override fun isValid(value: Double): Boolean = value in min..max
}

class StringParam(
    key: String,
    defaultValue: String,
    val maxLength: Int,
    description: String,
) : FeatureParam<String>(key, defaultValue, description) {
    init {
        require(maxLength > 0) { "$key: maxLength must be positive" }
        require(defaultValue.length <= maxLength) { "$key: default too long" }
    }

    override fun parse(element: JsonElement): String? =
        (element as? JsonPrimitive)?.contentOrNull

    override fun encode(value: String): JsonElement = JsonPrimitive(value)

    override fun isValid(value: String): Boolean = value.length <= maxLength
}

class EnumParam(
    key: String,
    defaultValue: String,
    val allowed: Set<String>,
    description: String,
) : FeatureParam<String>(key, defaultValue, description) {
    init {
        require(allowed.isNotEmpty()) { "$key: allowed values required" }
        require(defaultValue in allowed) { "$key: default must be one of $allowed" }
    }

    override fun parse(element: JsonElement): String? =
        (element as? JsonPrimitive)?.contentOrNull

    override fun encode(value: String): JsonElement = JsonPrimitive(value)

    override fun isValid(value: String): Boolean = value in allowed
}

class StringListParam(
    key: String,
    defaultValue: List<String>,
    val maxItems: Int,
    val maxItemLength: Int,
    description: String,
) : FeatureParam<List<String>>(key, defaultValue, description) {
    init {
        require(maxItems > 0) { "$key: maxItems must be positive" }
        require(defaultValue.size <= maxItems) { "$key: default has too many items" }
        require(defaultValue.all { it.length <= maxItemLength }) {
            "$key: default item too long"
        }
    }

    override fun parse(element: JsonElement): List<String>? {
        val array = element as? JsonArray ?: return null
        return array.map { (it as? JsonPrimitive)?.contentOrNull ?: return null }
    }

    override fun encode(value: List<String>): JsonElement =
        JsonArray(value.map { JsonPrimitive(it) })

    override fun isValid(value: List<String>): Boolean =
        value.size <= maxItems && value.all { it.length <= maxItemLength }
}

/** Escape hatch for structured copy/config. Size is capped to protect the cache. */
class JsonParam(
    key: String,
    defaultValue: JsonElement = JsonNull,
    val maxChars: Int = 8_192,
    description: String,
) : FeatureParam<JsonElement>(key, defaultValue, description) {
    init {
        require(defaultValue.toString().length <= maxChars) { "$key: default too large" }
    }

    override fun parse(element: JsonElement): JsonElement = element

    override fun encode(value: JsonElement): JsonElement = value

    override fun isValid(value: JsonElement): Boolean =
        value.toString().length <= maxChars
}

/**
 * Compile-time parameter registry. Adding a parameter here is the only way to
 * read it remotely; unknown wire keys are ignored.
 */
object FeatureParams {
    val FOCUS_DEFAULT_MINUTES = IntParam(
        "config.focus.defaultMinutes", 25, 1, 180, "Default focus session length",
    )
    val FOCUS_SHORT_BREAK_MINUTES = IntParam(
        "config.focus.shortBreakMinutes", 5, 1, 60, "Short break length",
    )
    val FOCUS_LONG_BREAK_INTERVAL = IntParam(
        "config.focus.longBreakInterval", 2, 1, 10, "Sessions between long breaks",
    )
    val FOCUS_AUTO_START_BREAK = BoolParam(
        "config.focus.autoStartBreak", true, "Start a break after a focus session",
    )
    val FOCUS_SOUND = EnumParam(
        "config.focus.sound",
        "forest",
        setOf("forest", "rain", "ocean", "embers", "music", "tick_tock", "white_noise", "vibration", "none"),
        "Default focus sound",
    )
    val FOCUS_VOLUME = IntParam(
        "config.focus.volume", 55, 0, 100, "Default focus sound volume (%)",
    )
    val HOME_DAILY_GOAL = IntParam(
        "config.home.dailyGoal", 1, 1, 20, "Daily focus goal (sessions)",
    )
    val MISSIONS_DAILY_COUNT = IntParam(
        "config.missions.dailyCount", 3, 1, 10, "Daily missions shown",
    )
    val NOTIFICATIONS_REMINDER_MINUTES = IntParam(
        "config.notifications.reminderMinutes", 60, 5, 1_440, "Reminder cadence (minutes)",
    )
    val UPDATE_REMIND_AFTER_HOURS = IntParam(
        "config.update.remindAfterHours", 24, 1, 720, "Delay between soft-update prompts",
    )
    val MAINTENANCE_RETRY_SECONDS = IntParam(
        "config.maintenance.retrySeconds", 60, 5, 3_600, "Maintenance check retry interval",
    )
    val SYNC_BATCH_OPS = IntParam(
        "config.sync.batchOps", 100, 1, 500, "Maximum sync operations per batch",
    )

    val all: List<FeatureParam<*>> = listOf(
        FOCUS_DEFAULT_MINUTES,
        FOCUS_SHORT_BREAK_MINUTES,
        FOCUS_LONG_BREAK_INTERVAL,
        FOCUS_AUTO_START_BREAK,
        FOCUS_SOUND,
        FOCUS_VOLUME,
        HOME_DAILY_GOAL,
        MISSIONS_DAILY_COUNT,
        NOTIFICATIONS_REMINDER_MINUTES,
        UPDATE_REMIND_AFTER_HOURS,
        MAINTENANCE_RETRY_SECONDS,
        SYNC_BATCH_OPS,
    )

    fun byKey(key: String): FeatureParam<*>? = all.firstOrNull { it.key == key }
}
