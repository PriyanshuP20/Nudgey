package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The shared empty state always exposes its artwork and one action. */
@RunWith(AndroidJUnit4::class)
class EmptyStateTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun emptyStateShowsArtAndRunsTheSingleAction() {
        var cleared = false
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                NudgeyEmptyState(
                    title = "No activities found",
                    body = "Try a different search or category.",
                    painter = ColorPainter(Color(0xFF4CAF50)),
                    actionLabel = "Clear search",
                    onAction = { cleared = true },
                )
            }
        }

        composeRule.onNodeWithTag("empty_state", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("empty_state_art", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("empty_state_action", useUnmergedTree = true)
            .performClick()
        composeRule.runOnIdle { assertTrue(cleared) }
    }
}
