package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.LocalNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.NudgeyPosture
import com.littlebridge.nudgey.core.designsystem.NudgeyWindowPosture
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.feature.focus.FocusScreen
import com.littlebridge.nudgey.feature.focus.FocusUiState
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A half-opened horizontal fold must stack the timer above the controls with
 * the hinge gap between them, rather than placing content across the fold.
 */
@RunWith(AndroidJUnit4::class)
class FoldPostureTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun tabletopStacksTimerAndControlsAroundTheHinge() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                CompositionLocalProvider(
                    LocalNudgeyPosture provides NudgeyWindowPosture(
                        posture = NudgeyPosture.TABLETOP,
                        hingeThickness = 28.dp,
                    ),
                ) {
                    FocusScreen(
                        state = FocusUiState(),
                        onClose = {},
                        onPauseResume = {},
                        onPauseBreak = {},
                        onSkipBreak = {},
                        onContinue = {},
                        onToggleNotifications = {},
                        onToggleKeepMeInFocus = {},
                        onDismissEndDialog = {},
                        onConfirmEnd = {},
                        onDismissPermissionDialog = {},
                        onOpenPermissionSettings = {},
                        onDismissError = {},
                        onRetry = {},
                        onReflect = {},
                    )
                }
            }
        }

        composeRule.waitForIdle()
        val timer = composeRule.onNodeWithTag("focus_timer_pane", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val controls = composeRule.onNodeWithTag("focus_controls_pane", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot

        assertTrue("Timer pane should have height", timer.height > 0f)
        assertTrue("Controls pane should have height", controls.height > 0f)
        assertTrue(
            "Timer $timer should sit above controls $controls around the hinge",
            timer.bottom <= controls.top + 1f,
        )
        assertTrue(
            "Hinge gap should separate the panes",
            controls.top - timer.bottom >= 20f,
        )
    }

    @Test
    fun bookPlacesTimerAndControlsEitherSideOfTheHinge() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                CompositionLocalProvider(
                    LocalNudgeyPosture provides NudgeyWindowPosture(
                        posture = NudgeyPosture.BOOK,
                        hingeThickness = 28.dp,
                    ),
                ) {
                    FocusScreen(
                        state = FocusUiState(),
                        onClose = {},
                        onPauseResume = {},
                        onPauseBreak = {},
                        onSkipBreak = {},
                        onContinue = {},
                        onToggleNotifications = {},
                        onToggleKeepMeInFocus = {},
                        onDismissEndDialog = {},
                        onConfirmEnd = {},
                        onDismissPermissionDialog = {},
                        onOpenPermissionSettings = {},
                        onDismissError = {},
                        onRetry = {},
                        onReflect = {},
                    )
                }
            }
        }

        composeRule.waitForIdle()
        val timer = composeRule.onNodeWithTag("focus_timer_pane", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val controls = composeRule.onNodeWithTag("focus_controls_pane", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot

        assertTrue("Timer $timer should sit left of controls $controls", timer.right <= controls.left + 1f)
        assertTrue("Hinge gap should separate the panes", controls.left - timer.right >= 20f)
    }
}

