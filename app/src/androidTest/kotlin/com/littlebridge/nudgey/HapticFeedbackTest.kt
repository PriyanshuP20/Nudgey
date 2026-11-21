package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.LocalHapticsEnabled
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.feature.home.HomeScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The semantic haptic map is wired through the real Home Start Focus control. */
@RunWith(AndroidJUnit4::class)
class HapticFeedbackTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun startFocusEmitsTheTimerStartHaptic() {
        val feedback = FakeHapticFeedback()
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                CompositionLocalProvider(
                    LocalHapticFeedback provides feedback,
                    LocalHapticsEnabled provides true,
                ) {
                    HomeScreen(
                        dateLabel = "SATURDAY, NOV 21",
                        greeting = "Good evening",
                    )
                }
            }
        }

        composeRule.onNodeWithTag("home_start_focus", useUnmergedTree = true)
            .performScrollTo()
            .performClick()

        assertEquals(listOf(HapticFeedbackType.ToggleOn), feedback.types)
    }

    @Test
    fun disablingHapticsSuppressesTheStartFocusHaptic() {
        val feedback = FakeHapticFeedback()
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                CompositionLocalProvider(
                    LocalHapticFeedback provides feedback,
                    LocalHapticsEnabled provides false,
                ) {
                    HomeScreen(
                        dateLabel = "SATURDAY, NOV 21",
                        greeting = "Good evening",
                    )
                }
            }
        }

        composeRule.onNodeWithTag("home_start_focus", useUnmergedTree = true)
            .performScrollTo()
            .performClick()

        assertTrue(feedback.types.isEmpty())
    }

    private class FakeHapticFeedback : HapticFeedback {
        val types = mutableListOf<HapticFeedbackType>()

        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            types += hapticFeedbackType
        }
    }
}
