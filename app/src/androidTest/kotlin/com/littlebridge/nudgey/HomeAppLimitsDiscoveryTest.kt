package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.feature.home.HomeScreen
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.app_limits_limit_reached
import com.littlebridge.nudgey.localization.app_limits_rules_count
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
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

    // The discovery card must not claim "Limit reached today" before any rule exists.
    // Pin both HomeScreen call sites (wide and narrow) so removing either
    // `showUsageStats = appLimitsCount > 0` argument fails CI.

    @Test
    fun usage_stats_are_hidden_at_zero_rules_in_narrow_layout() {
        renderHome(appLimitsCount = 0, width = NARROW_WIDTH, height = NARROW_HEIGHT)

        composeRule.onNodeWithTag("home_wide").assertDoesNotExist()
        composeRule.onNodeWithTag("home_app_limits").assertExists()
        composeRule.onNodeWithText(limitReachedCopy(), useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithText(rulesCountCopy(0), useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun usage_stats_are_shown_with_rules_in_narrow_layout() {
        renderHome(appLimitsCount = RULE_COUNT, width = NARROW_WIDTH, height = NARROW_HEIGHT)

        composeRule.onNodeWithTag("home_wide").assertDoesNotExist()
        composeRule.onNodeWithTag("home_app_limits").assertExists()
        composeRule.onNodeWithText(limitReachedCopy(), useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText(rulesCountCopy(RULE_COUNT), useUnmergedTree = true).assertExists()
    }

    @Test
    fun usage_stats_are_hidden_at_zero_rules_in_wide_layout() {
        renderHome(appLimitsCount = 0, width = WIDE_WIDTH, height = WIDE_HEIGHT)

        composeRule.onNodeWithTag("home_wide").assertExists()
        composeRule.onNodeWithTag("home_app_limits").assertExists()
        composeRule.onNodeWithText(limitReachedCopy(), useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithText(rulesCountCopy(0), useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun usage_stats_are_shown_with_rules_in_wide_layout() {
        renderHome(appLimitsCount = RULE_COUNT, width = WIDE_WIDTH, height = WIDE_HEIGHT)

        composeRule.onNodeWithTag("home_wide").assertExists()
        composeRule.onNodeWithTag("home_app_limits").assertExists()
        composeRule.onNodeWithText(limitReachedCopy(), useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText(rulesCountCopy(RULE_COUNT), useUnmergedTree = true).assertExists()
    }

    private fun renderHome(appLimitsCount: Int, width: Dp, height: Dp) {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                Box(Modifier.requiredSize(width, height)) {
                    HomeScreen(
                        dateLabel = "SATURDAY, 28 NOV",
                        greeting = "Good afternoon",
                        appLimitsEnabled = true,
                        appLimitsCount = appLimitsCount,
                        // remaining <= total makes limitReached true, so the
                        // regression copy is present whenever the row renders.
                        appLimitsRemainingMinutes = 0,
                        appLimitsTotalMinutes = 120,
                    )
                }
            }
        }
    }

    private fun limitReachedCopy(): String = runBlocking {
        getString(Res.string.app_limits_limit_reached)
    }

    private fun rulesCountCopy(count: Int): String = runBlocking {
        getString(Res.string.app_limits_rules_count, count)
    }

    private companion object {
        const val RULE_COUNT = 2
        val NARROW_WIDTH = 400.dp
        val NARROW_HEIGHT = 800.dp
        val WIDE_WIDTH = 900.dp
        val WIDE_HEIGHT = 500.dp
    }
}
