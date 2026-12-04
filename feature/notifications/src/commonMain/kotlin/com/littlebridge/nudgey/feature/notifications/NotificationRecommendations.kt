package com.littlebridge.nudgey.feature.notifications

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.RemoteActivity
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.feature.notifications.resources.Res as NotificationsRes
import com.littlebridge.nudgey.feature.notifications.resources.recommendation_journal
import com.littlebridge.nudgey.feature.notifications.resources.recommendation_music
import com.littlebridge.nudgey.feature.notifications.resources.recommendation_walk
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.activity_journal_title
import com.littlebridge.nudgey.localization.activity_music_title
import com.littlebridge.nudgey.localization.activity_walk_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** Recommendation card model (copy resolved before rendering). */
data class NotificationRecommendation(
    val activityId: String,
    val title: String,
    val durationMinutes: Int,
    val image: DrawableResource,
    val artSlot: ThemeAssetSlot,
    val icon: ImageVector,
)

/**
 * Notification-center recommendations. Server-driven when an activity snapshot
 * exists (top-3 by popularity, task_13); the three shipped cards remain the
 * pre-fetch/offline fallback.
 */
@Composable
internal fun rememberNotificationRecommendations(): List<NotificationRecommendation> {
    val repository = koinInject<ActivityContentRepository>()
    val snapshot by repository.snapshot.collectAsStateWithLifecycle()
    val language by koinInject<LocaleController>().current.collectAsStateWithLifecycle()

    if (snapshot.revision <= 0) {
        return listOf(
            NotificationRecommendation(
                activityId = "go-for-a-walk",
                title = stringResource(Res.string.activity_walk_title),
                durationMinutes = 5,
                image = NotificationsRes.drawable.recommendation_walk,
                artSlot = ThemeAssetSlot.RECOMMENDATION_WALK,
                icon = Icons.Outlined.DirectionsWalk,
            ),
            NotificationRecommendation(
                activityId = "listen-to-music",
                title = stringResource(Res.string.activity_music_title),
                durationMinutes = 10,
                image = NotificationsRes.drawable.recommendation_music,
                artSlot = ThemeAssetSlot.RECOMMENDATION_MUSIC,
                icon = Icons.Outlined.MusicNote,
            ),
            NotificationRecommendation(
                activityId = "journal",
                title = stringResource(Res.string.activity_journal_title),
                durationMinutes = 10,
                image = NotificationsRes.drawable.recommendation_journal,
                artSlot = ThemeAssetSlot.RECOMMENDATION_JOURNAL,
                icon = Icons.Outlined.Edit,
            ),
        )
    }

    return snapshot.items
        .sortedByDescending { it.popularity }
        .take(3)
        .mapNotNull { remote -> remote.toRecommendation(language.tag) }
}

@Composable
private fun RemoteActivity.toRecommendation(localeTag: String?): NotificationRecommendation? {
    val title = when (id) {
        "go-for-a-walk" -> stringResource(Res.string.activity_walk_title)
        "listen-to-music" -> stringResource(Res.string.activity_music_title)
        "journal" -> stringResource(Res.string.activity_journal_title)
        else -> localizedTitle(localeTag) ?: return null
    }
    return NotificationRecommendation(
        activityId = id,
        title = title,
        durationMinutes = durationMinutes,
        image = recommendationImage(),
        artSlot = recommendationSlot(),
        icon = categoryIcon(),
    )
}

private fun RemoteActivity.localizedTitle(localeTag: String?): String? {
    val tag = localeTag?.substringBefore('-')?.lowercase()
    return (tag?.let { copy[it] })?.title ?: copy["en"]?.title ?: copy.values.firstOrNull()?.title
}

private fun RemoteActivity.recommendationImage(): DrawableResource = when (artRef) {
    "activity_walk" -> NotificationsRes.drawable.recommendation_walk
    "activity_sapling_dim" -> NotificationsRes.drawable.recommendation_music
    else -> NotificationsRes.drawable.recommendation_journal
}

private fun RemoteActivity.recommendationSlot(): ThemeAssetSlot = when (artRef) {
    "activity_walk" -> ThemeAssetSlot.RECOMMENDATION_WALK
    "activity_sapling_dim" -> ThemeAssetSlot.RECOMMENDATION_MUSIC
    else -> ThemeAssetSlot.RECOMMENDATION_JOURNAL
}

private fun RemoteActivity.categoryIcon(): ImageVector = when (category.uppercase()) {
    "MOVE" -> Icons.Outlined.DirectionsWalk
    "CREATE" -> Icons.Outlined.Palette
    "LEARN" -> Icons.Outlined.MenuBook
    "CONNECT" -> Icons.Outlined.Groups
    else -> Icons.Outlined.SelfImprovement
}