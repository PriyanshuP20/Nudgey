package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotion
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotionResolved
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.feature.focus.FocusPhase
import com.littlebridge.nudgey.feature.focus.FocusScreen
import com.littlebridge.nudgey.feature.focus.FocusUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FocusPostcardTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun completedSessionExposesSharePostcard() {
        var shared: Pair<String, String>? = null
        val duration = 25 * 60_000L
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalReduceMotionResolved provides true,
            ) {
                AppTheme(ThemeChoice.FOREST) {
                    FocusScreen(
                        state = FocusUiState(
                            phase = FocusPhase.COMPLETED,
                            durationMinutes = 25,
                            ambientAnimation = false,
                            autoStartBreak = false,
                            completedSession = CompletedFocusSession(
                                id = "postcard-test",
                                durationMillis = duration,
                                startedAtEpochMillis = 1_700_000_000_000L,
                                completedAtEpochMillis = 1_700_001_500_000L,
                                completedEpochDay = 20_000L,
                            ),
                            stats = FocusStats(sessionsToday = 1, streakDays = 1),
                        ),
                        onClose = {},
                        onPauseResume = {},
                        onPauseBreak = {},
                        onSkipBreak = {},
                        onContinue = {},
                        onDismissEndDialog = {},
                        onConfirmEnd = {},
                        onDismissError = {},
                        onRetry = {},
                        onReflect = {},
                        onShare = { title, body -> shared = title to body },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("focus_share_postcard").performClick()
        composeRule.waitForIdle()
        val result = shared
        assertTrue("share callback should fire", result != null)
        assertTrue(result!!.first.contains("postcard", ignoreCase = true))
        assertTrue(result.second.contains("25"))
        assertTrue(result.second.contains("#Nudgey"))
    }
}
