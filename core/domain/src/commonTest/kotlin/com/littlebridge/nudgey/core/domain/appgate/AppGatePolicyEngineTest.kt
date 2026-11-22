package com.littlebridge.nudgey.core.domain.appgate

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppGatePolicyEngineTest {

    private val now = 1_000_000L
    private val rule = AppLimitRule(
        id = "instagram",
        packageName = "com.instagram.android",
        appLabel = "Instagram",
        mode = AppLimitMode.NUDGE,
        dailyLimitMinutes = 30,
    )

    @Test
    fun `allowed app below the limit with no pause is silent`() {
        assertEquals(
            AppGateAction.NONE,
            decide(rule, usageMinutes = 10, foreground = "com.instagram.android"),
        )
    }

    @Test
    fun `limit reached becomes a nudge or hard gate`() {
        assertEquals(
            AppGateAction.NUDGE,
            decide(rule, usageMinutes = 30, foreground = "com.instagram.android"),
        )
        assertEquals(
            AppGateAction.HARD_GATE,
            decide(
                rule.copy(mode = AppLimitMode.PREVENT),
                usageMinutes = 31,
                foreground = "com.instagram.android",
            ),
        )
    }

    @Test
    fun `open pause appears before the limit and only once until reset`() {
        val paused = rule.copy(openPauseSeconds = 5)
        assertEquals(
            AppGateAction.OPEN_PAUSE,
            decide(paused, usageMinutes = 5, foreground = "com.instagram.android"),
        )
        assertEquals(
            AppGateAction.NONE,
            decide(
                paused.copy(pauseUntilEpochMillis = now + 60_000),
                usageMinutes = 5,
                foreground = "com.instagram.android",
            ),
        )
    }

    @Test
    fun `snooze and grace suppress interventions`() {
        assertEquals(
            AppGateAction.NONE,
            decide(
                rule.copy(snoozeUntilEpochMillis = now + 1),
                usageMinutes = 40,
                foreground = "com.instagram.android",
            ),
        )
        assertEquals(
            AppGateAction.NONE,
            decide(
                rule.copy(graceUntilEpochMillis = now + 1),
                usageMinutes = 40,
                foreground = "com.instagram.android",
            ),
        )
    }

    @Test
    fun `focus shield gates prevent rules and ignores other apps`() {
        assertEquals(
            AppGateAction.HARD_GATE,
            decide(
                rule.copy(mode = AppLimitMode.PREVENT),
                usageMinutes = 0,
                foreground = "com.instagram.android",
                focusActive = true,
            ),
        )
        assertEquals(
            AppGateAction.NUDGE,
            decide(rule, usageMinutes = 60, foreground = "com.instagram.android", focusActive = true),
        )
        assertEquals(
            AppGateAction.NONE,
            decide(rule, usageMinutes = 60, foreground = "com.example.other"),
        )
    }

    @Test
    fun `focus shield outranks snooze and grace`() {
        assertEquals(
            AppGateAction.HARD_GATE,
            AppGatePolicyEngine.decide(
                rule = rule.copy(
                    mode = AppLimitMode.PREVENT,
                    snoozeUntilEpochMillis = now + 60_000,
                    graceUntilEpochMillis = now + 60_000,
                ),
                usageMinutes = 0,
                foregroundPackage = "com.instagram.android",
                focusActive = true,
                nowEpochMillis = now,
            ),
        )
    }

    @Test
    fun `allowlisted recovery apps are never gated`() {
        val dialer = rule.copy(
            packageName = "com.google.android.dialer",
            appLabel = "Phone",
            mode = AppLimitMode.PREVENT,
            dailyLimitMinutes = 5,
        )
        assertEquals(
            AppGateAction.NONE,
            AppGatePolicyEngine.decide(
                rule = dialer,
                usageMinutes = 120,
                foregroundPackage = "com.google.android.dialer",
                focusActive = true,
                nowEpochMillis = now,
            ),
        )
        assertTrue(AppGatePolicyEngine.isAllowlisted("com.android.settings"))
        assertTrue(AppGatePolicyEngine.isAllowlisted("com.littlebridge.nudgey"))
    }

    private fun decide(
        rule: AppLimitRule,
        usageMinutes: Int,
        foreground: String?,
        focusActive: Boolean = false,
    ) = AppGatePolicyEngine.decide(
        rule = rule,
        usageMinutes = usageMinutes,
        foregroundPackage = foreground,
        focusActive = focusActive,
        nowEpochMillis = now,
    )
}
