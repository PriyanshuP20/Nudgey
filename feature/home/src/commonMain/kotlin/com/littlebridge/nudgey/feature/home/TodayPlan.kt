package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal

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
)

internal fun recommendToday(
    goal: OnboardingGoal,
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
    val goalMet = sessionsToday >= dailyGoalSessions
    val minutes = if (goalMet) {
        minOf(base, 15)
    } else {
        base.coerceIn(10, 50)
    }.let { raw -> ((raw + 2) / 5) * 5 }
    val preferredIds = when (goal) {
        OnboardingGoal.LESS_FOCUS -> listOf("read-a-book", "listen-to-music", "stretch", "go-for-a-walk")
        OnboardingGoal.BUILD_HABIT -> listOf("go-for-a-walk", "stretch", "read-a-book", "listen-to-music")
        OnboardingGoal.SLEEP_BETTER -> listOf("listen-to-music", "read-a-book", "stretch", "go-for-a-walk")
        OnboardingGoal.REDUCE_SCROLLING -> listOf("go-for-a-walk", "stretch", "listen-to-music", "read-a-book")
    }
    val activity = preferredIds.firstNotNullOfOrNull { id -> activities.firstOrNull { it.id == id } }
        ?: activities.firstOrNull()
    return TodayPlan(focusMinutes = minutes, activity = activity)
}
