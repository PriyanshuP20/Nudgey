package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal

internal data class HomePlan(
    val focusMinutes: Int,
    val orderedActivities: List<FeaturedActivity>,
)

fun plannedFocusMinutes(goal: OnboardingGoal?, fallbackMinutes: Int): Int =
    goal?.let(::firstSessionMinutes) ?: fallbackMinutes

internal fun homePlan(
    goal: OnboardingGoal?,
    fallbackMinutes: Int,
    sessionsToday: Int,
    dailyGoalSessions: Int,
    activities: List<FeaturedActivity>,
): HomePlan {
    if (goal == null) {
        return HomePlan(focusMinutes = fallbackMinutes, orderedActivities = activities)
    }
    val recommended = recommendToday(
        goal = goal,
        sessionsToday = sessionsToday,
        dailyGoalSessions = dailyGoalSessions,
        activities = activities,
    )
    val preferred = recommended.activity
    val ordered = if (preferred == null) {
        activities
    } else {
        listOf(preferred) + activities.filterNot { it.id == preferred.id }
    }
    return HomePlan(
        focusMinutes = plannedFocusMinutes(goal, fallbackMinutes),
        orderedActivities = ordered,
    )
}
