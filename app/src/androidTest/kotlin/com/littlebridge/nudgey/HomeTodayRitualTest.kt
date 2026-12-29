package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.HomeScreen
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.home_check_in_hint
import com.littlebridge.nudgey.localization.home_check_in_hint_high
import com.littlebridge.nudgey.localization.home_check_in_hint_low
import com.littlebridge.nudgey.localization.home_chip_minutes
import com.littlebridge.nudgey.localization.home_hero_title
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The Today check-in tunes the hero plan and stays premium under interaction. */
@RunWith(AndroidJUnit4::class)
class HomeTodayRitualTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun checkInShowsPlanHintAndUpdatesHeroMinutes() {
        val mood = mutableStateOf<DailyMood?>(null)
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, 28 NOV",
                    greeting = "Good afternoon",
                    onboardingGoal = OnboardingGoal.BUILD_HABIT,
                    checkInMood = mood.value,
                    onCheckIn = { mood.value = it },
                )
            }
        }

        composeRule.onNodeWithTag("home_check_in").assertExists()
        composeRule.onNodeWithTag("home_check_in_hint")
            .assertTextEquals(string(Res.string.home_check_in_hint))
        composeRule.onNodeWithText(string(Res.string.home_hero_title, 15)).assertExists()

        composeRule.onNodeWithTag("home_mood_low").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_mood_low").assertIsSelected()
        composeRule.onNodeWithTag("home_check_in_hint")
            .assertTextEquals(string(Res.string.home_check_in_hint_low))
        composeRule.onNodeWithTag("home_check_in_plan")
            .assertTextEquals(string(Res.string.home_chip_minutes, 10))
        composeRule.onNodeWithText(string(Res.string.home_hero_title, 10)).assertExists()

        composeRule.onNodeWithTag("home_mood_high").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_mood_high").assertIsSelected()
        composeRule.onNodeWithTag("home_check_in_hint")
            .assertTextEquals(string(Res.string.home_check_in_hint_high))
        composeRule.onNodeWithTag("home_check_in_plan")
            .assertTextEquals(string(Res.string.home_chip_minutes, 20))
    }

    private fun string(resource: StringResource, vararg args: Any): String =
        runBlocking { getString(resource, *args) }
}
