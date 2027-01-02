package com.littlebridge.nudgey

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotion
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotionResolved
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.feature.appgate.AppGateOverlayKind
import com.littlebridge.nudgey.feature.appgate.AppGateOverlayScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A HARD_GATE has no dismiss control and Back is disabled, so its Focus and
 * Snooze actions must always be reachable: at 200% font scale and in a short
 * landscape window they scroll inside the safe-drawing area above the nav bar.
 */
@RunWith(AndroidJUnit4::class)
class AppGateOverlayLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hardGateActionsAreReachableAt200PercentFont() {
        runHardGate(width = 360, height = 640, fontScale = 2f)
    }

    @Test
    fun hardGateActionsAreReachableInShortLandscape() {
        runHardGate(width = 640, height = 320, fontScale = 1f)
    }

    private fun runHardGate(width: Int, height: Int, fontScale: Float) {
        var focusClicked = false
        var snoozeClicked = false
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = fontScale),
                LocalReduceMotionResolved provides true,
                LocalReduceMotion provides true,
            ) {
                AppTheme(ThemeChoice.FOREST) {
                    Box(Modifier.requiredSize(width.dp, height.dp)) {
                        AppGateOverlayScreen(
                            appLabel = "Chrome",
                            kind = AppGateOverlayKind.HARD_GATE,
                            usageMinutes = 31,
                            limitMinutes = 30,
                            onStartFocus = { focusClicked = true },
                            onSnooze = { snoozeClicked = true },
                            onContinue = null,
                            onDismiss = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("app_gate_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("app_gate_primary")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithTag("app_gate_snooze")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertTrue("Focus action was not reachable", focusClicked)
        assertTrue("Snooze action was not reachable", snoozeClicked)
    }
}
