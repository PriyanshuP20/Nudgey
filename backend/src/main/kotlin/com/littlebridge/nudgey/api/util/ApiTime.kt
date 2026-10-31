package com.littlebridge.nudgey.api.util

import com.littlebridge.nudgey.api.http.badRequest
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters

object ApiTime {
    const val SCHEMA_VERSION: Int = 1

    fun nowMillis(): Long = System.currentTimeMillis()

    fun zone(raw: String?): ZoneId {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: badRequest("timezone is required")
        return try {
            ZoneId.of(value)
        } catch (_: Exception) {
            badRequest("timezone must be a valid IANA zone")
        }
    }

    fun epochDay(epochMillis: Long, zone: ZoneId): Int =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate().toEpochDay().toInt()

    fun localDate(epochMillis: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    fun weeklyPeriodKey(epochMillis: Long, zone: ZoneId): String {
        val date = localDate(epochMillis, zone)
        val year = date.get(IsoFields.WEEK_BASED_YEAR)
        val week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        return "%d-W%02d".format(year, week)
    }

    fun periodKey(
        period: String,
        epochMillis: Long,
        zone: ZoneId,
        activeFromEpochDay: Int? = null,
        activeToEpochDay: Int? = null,
    ): String = when (period) {
        "DAILY" -> localDate(epochMillis, zone).toString()
        "WEEKLY" -> weeklyPeriodKey(epochMillis, zone)
        "SPECIAL" -> when {
            activeFromEpochDay != null && activeToEpochDay != null -> "$activeFromEpochDay..$activeToEpochDay"
            else -> "special"
        }
        else -> badRequest("unknown mission period")
    }

    fun requireSaneInstant(epochMillis: Long, now: Long = nowMillis()) {
        if (epochMillis < now - ONE_YEAR_MILLIS) {
            badRequest("timestamp is more than one year in the past")
        }
        if (epochMillis > now + SEVEN_DAYS_MILLIS) {
            badRequest("timestamp is more than seven days in the future")
        }
    }

    fun isoWeekStart(epochDay: Int): Int =
        LocalDate.ofEpochDay(epochDay.toLong())
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .toEpochDay()
            .toInt()

    fun isoWeekRange(epochDay: Int): IntRange {
        val start = isoWeekStart(epochDay)
        return start..(start + 6)
    }

    fun offset(epochMillis: Long): OffsetDateTime =
        OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC)

    fun instant(value: OffsetDateTime): Instant = value.toInstant()

    fun epochMillis(value: OffsetDateTime): Long = value.toInstant().toEpochMilli()

    private const val SEVEN_DAYS_MILLIS = 7L * 24 * 60 * 60 * 1000
    private const val ONE_YEAR_MILLIS = 365L * 24 * 60 * 60 * 1000
}
