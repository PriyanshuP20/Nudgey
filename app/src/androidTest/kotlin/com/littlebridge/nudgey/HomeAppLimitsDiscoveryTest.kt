package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.feature.home.HomeScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The App Limits discovery card is a capability advertisement on Home: it must be
 * present from first launch even with zero rules, replace the check-in card, sit
 * below Focus and the stats, and disappear when the feature flag is off.
 */
@RunWith(AndroidJUnit4::class)
class HomeAppLimitsDiscoveryTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun app_limits_card_is_visible_with_zero_rules_when_enabled() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, 28 NOV",
                    greeting = "Good afternoon",
                    appLimitsEnabled = true,
                    appLimitsCount = 0,
                )
            }
        }

        composeRule.onNodeWithTag("home_app_limits").assertExists()
        composeRule.onNodeWithTag("home_check_in").assertDoesNotExist()
    }

    @Test
    fun app_limits_card_is_below_focus_and_stats() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, 28 NOV",
                    greeting = "Good afternoon",
                    appLimitsEnabled = true,
                    appLimitsCount = 0,
                )
            }
        }

        val card = composeRule.onNodeWithTag("home_app_limits").fetchSemanticsNode().boundsInRoot
        val stat = composeRule.onNodeWithTag("home_focus_time_value").fetchSemanticsNode().boundsInRoot
        assertTrue("App Limits card $card should be below the focus stat $stat", card.top >= stat.bottom)
    }

    @Test
    fun app_limits_card_is_hidden_when_flag_is_off() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                HomeScreen(
                    dateLabel = "SATURDAY, 28 NOV",
                    greeting = "Good afternoon",
                    appLimitsEnabled = false,
                    appLimitsCount = 3,
                )
            }
        }

        composeRule.onNodeWithTag("home_app_limits").assertDoesNotExist()
    }
}
