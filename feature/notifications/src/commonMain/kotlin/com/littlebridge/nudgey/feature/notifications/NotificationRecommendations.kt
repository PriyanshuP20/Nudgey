package com.littlebridge.nudgey.feature.notifications

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MusicNote
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.notifications.resources.Res as NotificationsRes
import com.littlebridge.nudgey.feature.notifications.resources.recommendation_journal
import com.littlebridge.nudgey.feature.notifications.resources.recommendation_music
import com.littlebridge.nudgey.feature.notifications.resources.recommendation_walk
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data class NotificationRecommendation(
    val activityId: String,
    val title: StringResource,
    val durationMinutes: Int,
    val image: DrawableResource,
    val icon: ImageVector,
)

internal val notificationRecommendations = listOf(
    NotificationRecommendation(
        activityId = "go-for-a-walk",
        title = Res.string.activity_walk_title,
        durationMinutes = 5,
        image = NotificationsRes.drawable.recommendation_walk,
        icon = Icons.Outlined.DirectionsWalk,
    ),
    NotificationRecommendation(
        activityId = "listen-to-music",
        title = Res.string.activity_music_title,
        durationMinutes = 10,
        image = NotificationsRes.drawable.recommendation_music,
        icon = Icons.Outlined.MusicNote,
    ),
    NotificationRecommendation(
        activityId = "journal",
        title = Res.string.activity_journal_title,
        durationMinutes = 10,
        image = NotificationsRes.drawable.recommendation_journal,
        icon = Icons.Outlined.Edit,
    ),
)
