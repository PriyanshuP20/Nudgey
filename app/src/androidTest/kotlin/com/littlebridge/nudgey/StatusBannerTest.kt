package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyAppHealth
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAppHealth
import com.littlebridge.nudgey.core.designsystem.component.NudgeyStatusBanner
import com.littlebridge.nudgey.core.designsystem.component.NudgeyStatusKind
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.feature.home.HomeScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The shared status banner must announce itself and keep retry idempotent. */
@RunWith(AndroidJUnit4::class)
class StatusBannerTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun offlineBannerAnnouncesDetailsAndRetries() {
        var retries = 0
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                Column {
                    NudgeyStatusBanner(
                        kind = NudgeyStatusKind.OFFLINE,
                        onAction = { retries++ },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("status_banner", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("You’re offline")
            .assertIsDisplayed()
            .assert(
                SemanticsMatcher("title is a polite live region") { semantics ->
                    semantics.config.getOrNull(SemanticsProperties.LiveRegion) ==
                        LiveRegionMode.Polite
                },
            )

        composeRule.onNodeWithTag("status_banner_details", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithTag("status_banner_details_text", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("Hide details").assertIsDisplayed()

        composeRule.onNodeWithTag("status_banner_action", useUnmergedTree = true)
            .performClick()
        assertEquals(1, retries)
    }

    @Test
    fun retryIsIgnoredWhileOneIsInFlight() {
        var retries = 0
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                NudgeyStatusBanner(
                    kind = NudgeyStatusKind.SYNC,
                    onAction = { retries++ },
                    isRetrying = true,
                )
            }
        }

        composeRule.onNodeWithTag("status_banner_action", useUnmergedTree = true)
            .performClick()
        assertEquals(0, retries)
    }

    @Test
    fun homeShowsTheShellOfflineBanner() {
        var retries = 0
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                CompositionLocalProvider(
                    LocalNudgeyAppHealth provides NudgeyAppHealth(
                        offline = true,
                        onRetry = { retries++ },
                    ),
                ) {
                    HomeScreen(
                        dateLabel = "SATURDAY, NOV 21",
                        greeting = "Good evening",
                    )
                }
            }
        }

        composeRule.onNodeWithTag("status_banner", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("You’re offline").assertIsDisplayed()
        composeRule.onNodeWithTag("status_banner_action", useUnmergedTree = true)
            .performClick()
        assertEquals(1, retries)
    }
}

