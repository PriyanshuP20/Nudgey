package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme

/**
 * Fire's one-shot completion bloom, kept as a compatibility wrapper.
 *
 * The artwork now lives in the shared [NudgeyCelebrationBloom] so every theme
 * and every meaningful event draws from one choreography. This wrapper keeps
 * its original contract: it renders only for the Fire theme and keeps the
 * `fire_completion_glow` tag used by completion surfaces.
 */
@Composable
fun FireCelebration(modifier: Modifier = Modifier) {
    if (!nudgeyTheme().id.isFire) return
    NudgeyCelebrationBloom(
        event = NudgeyCelebrationEvent(
            id = "fire-celebration",
            kind = NudgeyCelebrationKind.FOCUS_COMPLETED,
        ),
        modifier = modifier.testTag("fire_completion_glow"),
    )
}
