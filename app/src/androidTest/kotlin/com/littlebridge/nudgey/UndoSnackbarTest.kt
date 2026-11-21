package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.component.LocalScreenReaderActive
import com.littlebridge.nudgey.core.designsystem.component.NudgeyUndoHost
import com.littlebridge.nudgey.core.designsystem.component.rememberNudgeyUndoController
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** One shared undo host: action restores, screen readers get a dismiss action. */
@RunWith(AndroidJUnit4::class)
class UndoSnackbarTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun undoActionRunsTheRestoreCallback() {
        var undone = false
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                val hostState = remember { SnackbarHostState() }
                val controller = rememberNudgeyUndoController(hostState)
                LaunchedEffect(Unit) {
                    controller.show("Notification deleted") { undone = true }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    NudgeyUndoHost(
                        hostState = hostState,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Undo").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Undo").performClick()
        composeRule.runOnIdle { assertTrue(undone) }
    }

    @Test
    fun screenReaderVariantKeepsAnExplicitDismiss() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                CompositionLocalProvider(LocalScreenReaderActive provides true) {
                    val hostState = remember { SnackbarHostState() }
                    val controller = rememberNudgeyUndoController(hostState)
                    LaunchedEffect(Unit) {
                        controller.show("Notification deleted") {}
                    }
                    Box(modifier = Modifier.fillMaxSize()) {
                        NudgeyUndoHost(
                            hostState = hostState,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Notification deleted")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Dismiss").assertIsDisplayed()
    }
}
