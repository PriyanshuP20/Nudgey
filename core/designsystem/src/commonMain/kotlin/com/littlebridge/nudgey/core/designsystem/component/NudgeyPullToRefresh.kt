package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.refresh
import org.jetbrains.compose.resources.stringResource

/**
 * Shared pull-to-refresh container.
 *
 * Behaviour:
 * - the gesture is ignored while [isRefreshing], so a fast second pull cannot
 *   start a duplicate request;
 * - the indicator uses the active theme's accent and glass tint;
 * - TalkBack exposes a "Refresh" custom action, which is the only way to
 *   trigger a refresh when the content itself does not scroll.
 */
@Composable
fun NudgeyPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = nudgeyTheme().palette
    val state = rememberPullToRefreshState()
    val refreshLabel = stringResource(Res.string.refresh)

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { if (!isRefreshing) onRefresh() },
        modifier = modifier
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(refreshLabel) {
                        if (isRefreshing) {
                            false
                        } else {
                            onRefresh()
                            true
                        }
                    },
                )
            }
            .testTag("pull_to_refresh"),
        state = state,
        contentAlignment = contentAlignment,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = palette.glassTintTop.copy(alpha = 0.96f),
                color = palette.accent,
            )
        },
        content = content,
    )
}
