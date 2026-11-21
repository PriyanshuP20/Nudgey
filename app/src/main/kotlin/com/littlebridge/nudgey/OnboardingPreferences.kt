package com.littlebridge.nudgey

import android.content.Context
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal

/** Small prefs bridge shared by onboarding, Today and the app shell. */
object OnboardingPreferences {
    private const val FILE = "nudgey_onboarding"
    private const val KEY_SEEN = "value_props_seen"
    private const val KEY_PAGE = "value_props_page"
    private const val KEY_GOAL = "onboarding_goal"
    private const val KEY_TODAY_DISMISSED = "today_dismissed_epoch_day"

    fun hasSeen(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SEEN, false)

    fun markSeen(context: Context) {
        prefs(context).edit().putBoolean(KEY_SEEN, true).apply()
    }

    fun page(context: Context): Int = prefs(context).getInt(KEY_PAGE, 0)

    fun setPage(context: Context, page: Int) {
        prefs(context).edit().putInt(KEY_PAGE, page).apply()
    }

    fun goal(context: Context): OnboardingGoal? {
        val stored = prefs(context).getString(KEY_GOAL, null) ?: return null
        return OnboardingGoal.entries.firstOrNull { it.name == stored }
    }

    fun setGoal(context: Context, goal: OnboardingGoal) {
        prefs(context).edit().putString(KEY_GOAL, goal.name).apply()
    }

    fun todayDismissedEpochDay(context: Context): Long =
        prefs(context).getLong(KEY_TODAY_DISMISSED, Long.MIN_VALUE)

    fun dismissToday(context: Context, epochDay: Long) {
        prefs(context).edit().putLong(KEY_TODAY_DISMISSED, epochDay).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
