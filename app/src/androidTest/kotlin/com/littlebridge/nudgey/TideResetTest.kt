package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.feature.home.HomeScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The broken-streak card must stay gentle, actionable, and dismissible. */
@RunWith(AndroidJUnit4::class)
class TideResetTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun brokenStreakOffersAGentleRestart() {
        var started = false
        composeRule.setContent {
            AppTheme(ThemeChoice.OCEAN) {
                HomeScreen(
                    dateLabel = "THURSDAY, NOV 19",
                    greeting = "Good morning",
                    streakDays = 0,
                    bestStreakDays = 5,
                    onStartFocus = { _ -> started = true },
                )
            }
        }

        composeRule.onNodeWithTag("home_tide_reset", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("home_tide_reset_start", useUnmergedTree = true)
            .performClick()
        assertTrue(started)

        composeRule.onNodeWithTag("home_tide_reset_later", useUnmergedTree = true)
            .performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("home_tide_reset", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun noCardWhenThereWasNoStreak() {
        composeRule.setContent {
            AppTheme(ThemeChoice.OCEAN) {
                HomeScreen(
                    dateLabel = "THURSDAY, NOV 19",
                    greeting = "Good morning",
                    streakDays = 0,
                    bestStreakDays = 0,
                )
            }
        }

        composeRule.onAllNodesWithTag("home_tide_reset", useUnmergedTree = true)
            .assertCountEquals(0)
    }
}
