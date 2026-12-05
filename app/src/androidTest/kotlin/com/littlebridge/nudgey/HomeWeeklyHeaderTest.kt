package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.HomeScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeWeeklyHeaderTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun weeklyStripShowsThreeSessionTarget() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, DEC 5",
                    greeting = "Good morning",
                    sessionsThisWeek = 2,
                    weeklyTarget = 3,
                )
            }
        }
        composeRule.onNodeWithTag("home_week_progress").assertIsDisplayed()
        composeRule.onNodeWithText("2 of 3 sessions").assertIsDisplayed()
    }

    @Test
    fun goalChangeUpdatesHeroAndStartMinutes() {
        var goal by mutableStateOf(OnboardingGoal.BUILD_HABIT)
        var startedMinutes: Int? = null
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, DEC 5",
                    greeting = "Good morning",
                    onboardingGoal = goal,
                    onStartFocus = { startedMinutes = it },
                )
            }
        }
        composeRule.onNodeWithText("Take 15 minutes back.").assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_focus").performScrollTo().performClick()
        assertEquals(15, startedMinutes)

        composeRule.runOnIdle { goal = OnboardingGoal.REDUCE_SCROLLING }
        composeRule.onNodeWithText("Take 25 minutes back.").assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_focus").performScrollTo().performClick()
        assertEquals(25, startedMinutes)
    }
}
