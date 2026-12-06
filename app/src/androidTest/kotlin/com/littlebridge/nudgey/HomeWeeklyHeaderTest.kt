package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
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
        composeRule.onNodeWithText("This week: 2 of 3 sessions").assertIsDisplayed()
    }

    @Test
    fun weeklyStripShowsZeroAndCompleteStates() {
        var sessionsThisWeek by mutableStateOf(0)
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, DEC 5",
                    greeting = "Good morning",
                    sessionsThisWeek = sessionsThisWeek,
                    weeklyTarget = 3,
                )
            }
        }
        composeRule.onNodeWithText("This week: 0 of 3 sessions").assertIsDisplayed()

        composeRule.runOnIdle { sessionsThisWeek = 3 }
        composeRule.onNodeWithText("This week’s goal complete").assertIsDisplayed()
    }

    @Test
    fun weeklyStripRemainsVisibleAtTwoHundredPercentFont() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 2f),
            ) {
                AppTheme(ThemeChoice.FOREST) {
                    HomeScreen(
                        dateLabel = "SATURDAY, DEC 5",
                        greeting = "Good morning",
                        sessionsThisWeek = 2,
                        weeklyTarget = 3,
                    )
                }
            }
        }
        composeRule.onNodeWithTag("home_week_progress").assertIsDisplayed()
        composeRule.onNodeWithText("This week: 2 of 3 sessions").assertIsDisplayed()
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
