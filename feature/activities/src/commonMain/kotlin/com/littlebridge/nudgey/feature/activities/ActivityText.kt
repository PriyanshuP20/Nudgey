package com.littlebridge.nudgey.feature.activities

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * Copy for an activity: bundled resources (localized in-app, unchanged for
 * shipped ids) or server copy (task_12 D-02: server copy for ids the app does
 * not ship, locale chain server → en).
 */
sealed interface ActivityText {
    data class Bundled(val resource: StringResource) : ActivityText
    data class Remote(val text: String) : ActivityText
}

@Composable
fun ActivityText.resolve(): String = when (this) {
    is ActivityText.Bundled -> stringResource(resource)
    is ActivityText.Remote -> text
}

/** Non-composable resolution (view models, notification copy). */
suspend fun ActivityText.resolveText(): String = when (this) {
    is ActivityText.Bundled -> getString(resource)
    is ActivityText.Remote -> text
}
