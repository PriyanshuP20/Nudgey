package com.littlebridge.nudgey.api.util

import com.littlebridge.nudgey.api.account.DevicePatchRequest
import com.littlebridge.nudgey.api.account.DeviceRegistrationRequest
import com.littlebridge.nudgey.api.account.FeedbackRequest
import com.littlebridge.nudgey.api.account.Preferences
import com.littlebridge.nudgey.api.http.ApiException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ValidationAndTimeTest {

    @Test
    fun `uuid validates trimmed values and rejects malformed input`() {
        val id = UUID.randomUUID()
        assertEquals(id, Validation.uuid(" $id "))
        assertFailsWith<ApiException> { Validation.uuid(null) }
        assertFailsWith<ApiException> { Validation.uuid("  ") }
        assertFailsWith<ApiException> { Validation.uuid("not-a-uuid", "jobId") }
    }

    @Test
    fun `session ids accept opaque values and map to stable uuids`() {
        assertEquals("legacy:id-1", Validation.sessionId("legacy:id-1"))
        assertFailsWith<ApiException> { Validation.sessionId("bad id with spaces") }
        assertFailsWith<ApiException> { Validation.sessionId("") }

        val real = UUID.randomUUID().toString()
        assertEquals(UUID.fromString(real), Validation.sessionUuid(real))
        val first = Validation.sessionUuid("legacy:id-1")
        val second = Validation.sessionUuid("legacy:id-1")
        assertEquals(first, second)
        assertFalse(first.toString() == real)
    }

    @Test
    fun `semver locale and timezone validation`() {
        assertEquals("1.2.3", Validation.semver(" 1.2.3 "))
        assertEquals("1.2.3-beta.1", Validation.semver("1.2.3-beta.1"))
        assertFailsWith<ApiException> { Validation.semver("1.2") }
        assertFailsWith<ApiException> { Validation.semver(null) }

        assertEquals("en-US", Validation.locale(" en-US "))
        assertEquals("hi", Validation.locale("hi"))
        assertFailsWith<ApiException> { Validation.locale("not a locale") }
        assertFailsWith<ApiException> { Validation.locale("") }

        assertEquals("UTC", Validation.timezone(" UTC "))
        assertFailsWith<ApiException> { Validation.timezone("Not/AZone") }
        assertFailsWith<ApiException> { Validation.timezone("x".repeat(65)) }
    }

    @Test
    fun `display name and device model are bounded and control free`() {
        assertEquals("Priya", Validation.displayName("  Priya  "))
        assertEquals(null, Validation.displayName(null))
        assertEquals(null, Validation.displayName("   "))
        assertFailsWith<ApiException> { Validation.displayName("x".repeat(81)) }
        assertFailsWith<ApiException> { Validation.displayName("bad\u0000name") }

        assertEquals("Pixel 9", Validation.deviceModel(" Pixel 9 "))
        assertEquals(null, Validation.deviceModel(" "))
        assertFailsWith<ApiException> { Validation.deviceModel("x".repeat(101)) }
    }

    @Test
    fun `page limits and cursors are bounded`() {
        assertEquals(50, Validation.pageLimit(null, default = 50, max = 100))
        assertEquals(100, Validation.pageLimit("999", default = 50, max = 100))
        assertEquals(1, Validation.pageLimit("1", default = 50, max = 100))
        assertFailsWith<ApiException> { Validation.pageLimit("0", default = 50, max = 100) }
        assertFailsWith<ApiException> { Validation.pageLimit("-1", default = 50, max = 100) }

        assertEquals(0L, Validation.cursor(null))
        assertEquals(0L, Validation.cursor(" "))
        assertEquals(42L, Validation.cursor("42"))
        assertFailsWith<ApiException> { Validation.cursor("-1") }
        assertFailsWith<ApiException> { Validation.cursor("abc") }
    }

    @Test
    fun `time helpers handle zones periods and sane instants`() {
        assertEquals(ZoneId.of("UTC"), ApiTime.zone(" UTC "))
        assertFailsWith<ApiException> { ApiTime.zone(" ") }
        assertFailsWith<ApiException> { ApiTime.zone("Mars/Olympus") }

        val now = 1_700_000_000_000L
        val zone = ZoneOffset.UTC
        val day = ApiTime.epochDay(now, zone)
        assertEquals(day, ApiTime.localDate(now, zone).toEpochDay().toInt())
        assertTrue(ApiTime.weeklyPeriodKey(now, zone).matches(Regex("\\d{4}-W\\d{2}")))
        assertEquals(ApiTime.localDate(now, zone).toString(), ApiTime.periodKey("DAILY", now, zone))
        assertEquals(ApiTime.weeklyPeriodKey(now, zone), ApiTime.periodKey("WEEKLY", now, zone))
        assertEquals("10..20", ApiTime.periodKey("SPECIAL", now, zone, activeFromEpochDay = 10, activeToEpochDay = 20))
        assertEquals("special", ApiTime.periodKey("SPECIAL", now, zone))
        assertFailsWith<ApiException> { ApiTime.periodKey("HOURLY", now, zone) }
        assertFailsWith<ApiException> { ApiTime.periodKey("BAD", now, zone) }

        ApiTime.requireSaneInstant(now, now = now)
        assertFailsWith<ApiException> { ApiTime.requireSaneInstant(now - 400L * 24 * 3600 * 1000, now = now) }
        assertFailsWith<ApiException> { ApiTime.requireSaneInstant(now + 8L * 24 * 3600 * 1000, now = now) }

        val weekStart = ApiTime.isoWeekStart(day)
        assertEquals(weekStart + 6, ApiTime.isoWeekRange(day).last)
        val offset = ApiTime.offset(now)
        assertEquals(now, ApiTime.epochMillis(offset))
        assertEquals(now, ApiTime.instant(offset).toEpochMilli())
    }

    @Test
    fun `preferences round trip and validate fields`() {
        val defaults = Preferences.fromJson(JsonObject(emptyMap()))
        assertEquals(25, defaults.defaultDurationMinutes)
        assertEquals("FOREST", defaults.focusSound)
        assertEquals(1, defaults.dailyGoalSessions)
        assertEquals(defaults, Preferences.fromJson(defaults.toJson()))

        val custom = Preferences.fromJson(
            buildJsonObject {
                put("defaultDurationMinutes", 40)
                put("keepMeInFocus", true)
                put("shortBreakMinutes", 10)
                put("longBreakIntervalSessions", 4)
                put("autoStartBreak", false)
                put("focusSound", "OCEAN")
                put("showMotivationalQuotes", false)
                put("ambientAnimation", false)
                put("screenStayAwake", false)
                put("autoStartScheduledSession", true)
                put("schedule", "DAILY")
                put("endSessionOnAppExit", true)
                put("dailyGoalSessions", 3)
            },
        )
        assertEquals(40, custom.defaultDurationMinutes)
        assertEquals(true, custom.keepMeInFocus)
        assertEquals("DAILY", custom.schedule)

        // Numeric fields encoded as strings fall back to defaults rather than crashing.
        val wrongTypes = Preferences.fromJson(
            buildJsonObject { put("defaultDurationMinutes", JsonPrimitive("40")) },
        )
        assertEquals(25, wrongTypes.defaultDurationMinutes)

        listOf(
            Preferences(defaultDurationMinutes = 0),
            Preferences(shortBreakMinutes = 99),
            Preferences(longBreakIntervalSessions = 0),
            Preferences(dailyGoalSessions = 0),
            Preferences(focusSound = "CAFE"),
            Preferences(schedule = "HOURLY"),
        ).forEach { invalid ->
            assertFailsWith<ApiException> { invalid.validate() }
        }
    }

    @Test
    fun `device registration and patch requests validate`() {
        val valid = DeviceRegistrationRequest(
            clientId = UUID.randomUUID().toString(),
            platform = "android",
            appVersion = "1.4.0",
            locale = "en-US",
            timezone = "Asia/Kolkata",
            deviceModel = "LM-F100",
        )
        val normalized = valid.validated()
        assertEquals(valid.clientId, normalized.clientId)
        assertEquals("LM-F100", normalized.deviceModel)

        assertFailsWith<ApiException> { valid.copy(platform = "web").validated() }
        assertFailsWith<ApiException> { valid.copy(clientId = "bad").validated() }
        assertFailsWith<ApiException> { valid.copy(appVersion = "1.4").validated() }
        assertFailsWith<ApiException> { valid.copy(locale = "bad locale").validated() }
        assertFailsWith<ApiException> { valid.copy(timezone = "Bad/Zone").validated() }

        assertEquals("token", DevicePatchRequest(fcmToken = "token").validated().fcmToken)
        assertEquals(
            listOf("announcements"),
            DevicePatchRequest(topics = listOf("announcements")).validated().topics,
        )
        assertFailsWith<ApiException> { DevicePatchRequest().validated() }
        assertFailsWith<ApiException> { DevicePatchRequest(fcmToken = "x".repeat(4097)).validated() }
        assertFailsWith<ApiException> { DevicePatchRequest(topics = List(21) { "announcements" }).validated() }
        assertFailsWith<ApiException> { DevicePatchRequest(topics = listOf("unknown")).validated() }
    }

    @Test
    fun `feedback request validates message category and bounds`() {
        val request = FeedbackRequest(" Great app ", "BUG", true).validated()
        assertEquals(" Great app ", request.message)
        assertEquals("BUG", request.category)
        assertFailsWith<ApiException> { FeedbackRequest(" ").validated() }
        assertFailsWith<ApiException> { FeedbackRequest("x".repeat(2001)).validated() }
        assertFailsWith<ApiException> { FeedbackRequest("ok", "SPAM").validated() }
        assertNotNull(FeedbackRequest("ok").validated())
    }
}
