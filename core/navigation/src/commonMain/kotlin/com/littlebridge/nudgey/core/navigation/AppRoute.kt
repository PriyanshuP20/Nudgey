package com.littlebridge.nudgey.core.navigation

/**
 * Central registry of top-level destinations. Feature modules reference these
 * routes from their own packages, keeping navigation decoupled from any single
 * feature while still allowing new features to be "plugged in" here.
 */
sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Today : AppRoute("today")
    data object Settings : AppRoute("settings")
    data object GuestUpgrade : AppRoute("guest-upgrade")
    data object Focus : AppRoute("focus")
    data object FocusSettings : AppRoute("focus-settings")
    data object Profile : AppRoute("profile")
    data object Journal : AppRoute("journal")
    data object Help : AppRoute("help")
    data object AppLimits : AppRoute("app-limits")
    data object ForestGrowing : AppRoute("forest/growing")
    data object ForestWorld : AppRoute("forest/world")
    data object ForestCollection : AppRoute("forest/collection")
    data object Missions : AppRoute("missions")
    data object Progress : AppRoute("progress")
    data object Notifications : AppRoute("notifications")
    data object MissionDetail : AppRoute("mission/{missionId}") {
        fun path(missionId: String): String = "mission/$missionId"
    }
    data object ActivityLanding : AppRoute("activities")
    data object ActivitiesAll : AppRoute("activities/all")
    data object ActivityDetail : AppRoute("activities/detail/{activityId}") {
        fun path(activityId: String): String = "activities/detail/$activityId"
    }
    data object ActivitySession : AppRoute("activities/session/{activityId}") {
        fun path(activityId: String): String = "activities/session/$activityId"
    }
    data object ActivityCompletion : AppRoute("activities/complete/{activityId}/{sessionId}") {
        fun path(activityId: String, sessionId: String): String =
            "activities/complete/$activityId/$sessionId"
    }
}
