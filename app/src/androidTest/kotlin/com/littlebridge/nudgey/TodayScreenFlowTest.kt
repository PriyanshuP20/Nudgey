package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.TodayScreen
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.home_check_in_hint_steady
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Today's check-in row reports the chosen mood and drives the plan hint. */
@RunWith(AndroidJUnit4::class)
class TodayScreenFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun setToday(mood: DailyMood?, onCheckIn: (DailyMood) -> Unit) {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                TodayScreen(
                    goal = OnboardingGoal.BUILD_HABIT,
                    mood = mood,
                    sessionsToday = 0,
                    dailyGoalSessions = 2,
                    streakDays = 3,
                    dateLabel = "SATURDAY, 28 NOV",
                    missionTitle = null,
                    missionDescription = null,
                    onStartFocus = {},
                    onOpenActivity = {},
                    onOpenMission = {},
                    onDismiss = {},
                    onCheckIn = onCheckIn,
                )
            }
        }
    }

    @Test
    fun checkInChipsReportTheSelectedMood() {
        val reported = mutableListOf<DailyMood>()
        setToday(mood = null, onCheckIn = reported::add)

        composeRule.onNodeWithTag("home_mood_low").performClick()
        composeRule.onNodeWithTag("home_mood_high").performClick()

        assertEquals(listOf(DailyMood.LOW, DailyMood.HIGH), reported)
    }

    @Test
    fun checkInHintFollowsTheSelectedMood() {
        composeRule.setContent {
            var mood by remember { mutableStateOf<DailyMood?>(null) }
            AppTheme(ThemeChoice.FOREST) {
                TodayScreen(
                    goal = OnboardingGoal.BUILD_HABIT,
                    mood = mood,
                    sessionsToday = 0,
                    dailyGoalSessions = 2,
                    streakDays = 0,
                    dateLabel = "SATURDAY, 28 NOV",
                    missionTitle = null,
                    missionDescription = null,
                    onStartFocus = {},
                    onOpenActivity = {},
                    onOpenMission = {},
                    onDismiss = {},
                    onCheckIn = { mood = it },
                )
            }
        }

        val expectedHint = runBlocking { getString(Res.string.home_check_in_hint_steady) }
        composeRule.onNodeWithTag("home_mood_steady").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(expectedHint).assertExists()
    }

    @Test
    fun dismissAndFocusActionsReportTheirCallbacks() {
        var dismissed = false
        var focusMinutes = 0
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                TodayScreen(
                    goal = OnboardingGoal.BUILD_HABIT,
                    mood = DailyMood.STEADY,
                    sessionsToday = 0,
                    dailyGoalSessions = 2,
                    streakDays = 0,
                    dateLabel = "SATURDAY, 28 NOV",
                    missionTitle = null,
                    missionDescription = null,
                    onStartFocus = { focusMinutes = it },
                    onOpenActivity = {},
                    onOpenMission = {},
                    onDismiss = { dismissed = true },
                    onCheckIn = {},
                )
            }
        }

        composeRule.onNodeWithTag("today_dismiss").performClick()
        composeRule.onNodeWithTag("today_focus_start").performClick()

        assertTrue("Today dismiss callback was not invoked", dismissed)
        assertTrue("Focus minutes were not reported", focusMinutes > 0)
    }
}
