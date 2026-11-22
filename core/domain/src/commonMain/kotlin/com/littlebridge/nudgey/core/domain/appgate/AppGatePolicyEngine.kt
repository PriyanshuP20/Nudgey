package com.littlebridge.nudgey.core.domain.appgate

/**
 * Pure intervention decision. Cooldowns and "already shown in this foreground
 * session" are tracked by the monitor; this function answers only what should
 * happen for the current state.
 */
object AppGatePolicyEngine {

    /**
     * Recovery-critical packages are never gated, even if a corrupted row or a
     * future picker regression produces a rule for them.
     */
    private val ALLOWLIST = setOf(
        "com.android.dialer",
        "com.google.android.dialer",
        "com.android.emergency",
        "com.android.settings",
        "com.google.android.settings",
        "com.android.launcher",
        "com.android.launcher3",
        "com.google.android.apps.nexuslauncher",
        "com.sec.android.app.launcher",
        "com.littlebridge.nudgey",
    )

    fun isAllowlisted(packageName: String): Boolean = packageName in ALLOWLIST

    fun decide(
        rule: AppLimitRule,
        usageMinutes: Int,
        foregroundPackage: String?,
        focusActive: Boolean,
        nowEpochMillis: Long,
    ): AppGateAction {
        if (!rule.enabled) return AppGateAction.NONE
        if (isAllowlisted(rule.packageName)) return AppGateAction.NONE
        if (foregroundPackage != rule.packageName) return AppGateAction.NONE

        // The focus shield outranks snooze/grace: a running focus session is a
        // deliberate commitment, not another intervention the user can dismiss.
        if (focusActive && rule.mode == AppLimitMode.PREVENT) {
            return AppGateAction.HARD_GATE
        }

        if (rule.snoozeUntilEpochMillis > nowEpochMillis) return AppGateAction.NONE
        if (rule.graceUntilEpochMillis > nowEpochMillis) return AppGateAction.NONE

        val reached = usageMinutes >= rule.dailyLimitMinutes
        if (!reached) {
            return if (rule.openPauseSeconds > 0 && rule.pauseUntilEpochMillis <= nowEpochMillis) {
                AppGateAction.OPEN_PAUSE
            } else {
                AppGateAction.NONE
            }
        }
        return if (rule.mode == AppLimitMode.PREVENT) {
            AppGateAction.HARD_GATE
        } else {
            AppGateAction.NUDGE
        }
    }

    fun remainingMinutes(rule: AppLimitRule, usageMinutes: Int): Int =
        (rule.dailyLimitMinutes - usageMinutes).coerceAtLeast(0)
}
