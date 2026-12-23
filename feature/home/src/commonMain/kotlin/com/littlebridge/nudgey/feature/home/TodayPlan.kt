package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import kotlin.math.roundToInt

internal enum class TodayReason { RECOVER, HABIT, WIND_DOWN, RESET, GOAL_MET }

/**
 * A first session is deliberately gentler than the full recommendation, but
 * still follows the intention the user picked: a calm 10 minutes for less
 * focus, a 15-minute habit, and a full first step for reducing scrolling.
 */
fun firstSessionMinutes(goal: OnboardingGoal): Int = when (goal) {
    OnboardingGoal.LESS_FOCUS -> 10
    OnboardingGoal.BUILD_HABIT -> 15
    OnboardingGoal.SLEEP_BETTER -> 15
    OnboardingGoal.REDUCE_SCROLLING -> 25
}

internal data class TodayPlan(
    val focusMinutes: Int,
    val activity: FeaturedActivity?,
    val reason: TodayReason,
)

/**
 * Gentle first-session length tuned by the daily arrival check-in. Low days
 * shorten the planned focus, high days lengthen it; no answer keeps the
 * onboarding goal's default length. Returns null when no goal is known so the
 * caller keeps the user's configured duration untouched.
 */
internal fun goalPlanFocusMinutes(goal: OnboardingGoal?, mood: DailyMood?): Int? {
    if (goal == null) return null
    val base = firstSessionMinutes(goal)
    return when (mood) {
        DailyMood.LOW -> (base - 5).coerceAtLeast(10)
        DailyMood.HIGH -> base + 5
        DailyMood.STEADY, null -> base
    }
}

internal fun recommendToday(
    goal: OnboardingGoal,
    mood: DailyMood?,
    sessionsToday: Int,
    dailyGoalSessions: Int,
    activities: List<FeaturedActivity>,
): TodayPlan {
    val base = when (goal) {
        OnboardingGoal.LESS_FOCUS -> 25
        OnboardingGoal.BUILD_HABIT -> 15
        OnboardingGoal.SLEEP_BETTER -> 20
        OnboardingGoal.REDUCE_SCROLLING -> 25
    }
    val moodAdjustment = when (mood) {
        DailyMood.LOW -> -5
        DailyMood.HIGH -> 5
        DailyMood.STEADY, null -> 0
    }
    val goalMet = sessionsToday >= dailyGoalSessions
    val minutes = if (goalMet) {
        minOf(base, 15)
    } else {
        (base + moodAdjustment).coerceIn(10, 50)
    }.let { raw -> ((raw + 2) / 5) * 5 }
    val preferredIds = when (goal) {
        OnboardingGoal.LESS_FOCUS -> listOf("read-a-book", "listen-to-music", "stretch", "go-for-a-walk")
        OnboardingGoal.BUILD_HABIT -> listOf("go-for-a-walk", "stretch", "read-a-book", "listen-to-music")
        OnboardingGoal.SLEEP_BETTER -> listOf("listen-to-music", "read-a-book", "stretch", "go-for-a-walk")
        OnboardingGoal.REDUCE_SCROLLING -> listOf("go-for-a-walk", "stretch", "listen-to-music", "read-a-book")
    }
    val ordered = if (mood == null) {
        activities
    } else {
        personalizeFeaturedActivities(activities, mood)
    }
    val activity = preferredIds.firstNotNullOfOrNull { id -> ordered.firstOrNull { it.id == id } }
        ?: ordered.firstOrNull()
    val reason = when {
        goalMet -> TodayReason.GOAL_MET
        mood == DailyMood.LOW -> TodayReason.RECOVER
        goal == OnboardingGoal.SLEEP_BETTER -> TodayReason.WIND_DOWN
        goal == OnboardingGoal.REDUCE_SCROLLING -> TodayReason.RESET
        else -> TodayReason.HABIT
    }
    return TodayPlan(focusMinutes = minutes, activity = activity, reason = reason)
}
