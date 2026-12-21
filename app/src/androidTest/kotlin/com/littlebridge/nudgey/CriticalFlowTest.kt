package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.today_focus_minutes
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Critical first-run and focus-session journeys. These tests use the real
 * MainActivity, real Koin graph, and the real focus repository; only transient
 * session state is reset before each focus test so the suite is deterministic.
 */
@RunWith(AndroidJUnit4::class)
class CriticalFlowTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
    }

    @Test
    fun onboardingContinueEntersHome() {
        launchApp(seenValueProps = false)

        composeRule.onNodeWithTag("onboarding_continue").assertIsDisplayed().performClick()
        waitForTag("onboarding_continue")
        composeRule.onNodeWithTag("onboarding_continue").performClick()
        waitForTag("onboarding_continue")
        composeRule.onNodeWithTag("onboarding_continue").performClick()

        waitForTag("onboarding_goal_step")
        composeRule.onNodeWithTag("onboarding_goal_build_habit").performClick()
        composeRule.onNodeWithTag("onboarding_goal_continue").performClick()

        waitForTag("premium_first_session_start")
        waitForTag("first_session_backdrop")
        composeRule.onNodeWithTag("first_session_backdrop", useUnmergedTree = true)
            .assertIsDisplayed()
        assertEquals(
            runBlocking { getString(Res.string.today_focus_minutes, 15) },
            textOf("onboarding_first_session_minutes"),
        )
        composeRule.onNodeWithTag("premium_first_session_explore").performClick()

        waitForTag("home_start_focus")
        composeRule.onNodeWithTag("home_start_focus").assertIsDisplayed()
    }

    @Test
    fun onboardingSkipEntersHomeWithDefaultGoal() {
        launchApp(seenValueProps = false)

        composeRule.onNodeWithTag("onboarding_skip").performClick()
        waitForTag("home_start_focus")
        composeRule.onNodeWithTag("home_start_focus").assertIsDisplayed()
        assertEquals(
            "BUILD_HABIT",
            context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
                .getString("onboarding_goal", null),
        )
    }

    @Test
    fun focusStartPauseResumeAndCancelEnd() {
        launchApp(seenValueProps = true)
        val focusTimeBefore = textOf("home_focus_time_value")

        startFocus()
        pauseFocus()
        resumeFocus()

        // Cancel the end confirmation and prove the session is still active.
        composeRule.onNodeWithTag("focus_close").performClick()
        waitForTag("focus_dialog_confirm")
        composeRule.onNodeWithTag("focus_dialog_dismiss").performClick()
        waitForNoTag("focus_dialog_confirm")
        waitForState("FOCUS TIME")

        // Confirm the end and return to Home. An early end must not add focus time.
        closeAndConfirmEnd()
        composeRule.onNodeWithTag("focus_screen").assertDoesNotExist()
        composeRule.onNodeWithTag("home_focus_time_value").assertTextEquals(focusTimeBefore)
    }

    @Test
    fun systemBackOpensEndDialogAndDismissKeepsSession() {
        launchApp(seenValueProps = true)
        startFocus()

        scenario!!.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }

        waitForTag("focus_dialog_confirm")
        composeRule.onNodeWithTag("focus_dialog_dismiss").performClick()
        waitForNoTag("focus_dialog_confirm")
        waitForState("FOCUS TIME")

        closeAndConfirmEnd()
    }

    @Test
    fun pausedSessionSurvivesActivityRecreation() {
        launchApp(seenValueProps = true)
        startFocus()
        pauseFocus()

        scenario!!.recreate()

        waitForTag("focus_screen")
        waitForState("PAUSED")

        closeAndConfirmEnd()
    }

    @Test
    fun runningSessionSurvivesBackgrounding() {
        launchApp(seenValueProps = true)
        startFocus()

        scenario!!.moveToState(Lifecycle.State.CREATED)
        scenario!!.moveToState(Lifecycle.State.RESUMED)

        waitForTag("focus_screen")
        waitForState("FOCUS TIME")

        closeAndConfirmEnd()
    }

    @Test
    fun rapidStartTapsDoNotCreateDuplicateFocusScreens() {
        launchApp(seenValueProps = true)

        composeRule.onNodeWithTag("home_start_focus").performTouchInput {
            click()
            click()
        }

        waitForTag("focus_screen")
        composeRule.onAllNodesWithTag("focus_screen").assertCountEquals(1)
        waitForTag("focus_end_session")
        waitForNoTag("focus_intention_card")

        closeAndConfirmEnd()
    }

    private fun launchApp(seenValueProps: Boolean) {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, seenValueProps)
            .remove("value_props_page")
            .remove("onboarding_goal")
            .remove("today_dismissed_epoch_day")
            .commit()

        scenario = ActivityScenario.launch(MainActivity::class.java)

        if (seenValueProps) {
            waitForTag("home_start_focus")
            resetFocusState()
        } else {
            waitForTag("onboarding_continue")
        }
    }

    private fun resetFocusState() {
        val koin = GlobalContext.get()
        runBlocking {
            runCatching { koin.get<FocusSessionManager>().cancel() }
            runCatching { koin.get<BreakSessionManager>().clear() }
            runCatching {
                val repository = koin.get<FocusRepository>()
                while (true) {
                    val pending = repository.latestUnacknowledgedCompletion() ?: break
                    repository.acknowledgeCompletion(pending.id)
                }
            }
            runCatching { koin.get<FocusSystemController>().stopFocusReminder() }
            runCatching { koin.get<FocusSystemController>().cancelBreakReminder() }
        }
    }

    private fun startFocus() {
        composeRule.onNodeWithTag("home_start_focus").performClick()
        waitForTag("focus_screen")
        // Home's Start Focus starts the session directly (one tap); the end
        // action only exists while running/paused.
        waitForTag("focus_end_session")
        waitForNoTag("focus_intention_card")
        waitForState("FOCUS TIME")
    }

    private fun pauseFocus() {
        composeRule.onNodeWithTag("focus_pause_resume").performClick()
        waitForState("PAUSED")
    }

    private fun resumeFocus() {
        composeRule.onNodeWithTag("focus_pause_resume").performClick()
        waitForState("FOCUS TIME")
    }

    private fun closeAndConfirmEnd() {
        composeRule.onNodeWithTag("focus_close").performClick()
        waitForTag("focus_dialog_confirm")
        composeRule.onNodeWithTag("focus_dialog_confirm").performClick()
        waitForTag("home_start_focus")
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForNoTag(tag: String, timeoutMillis: Long = 10_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()
        }
    }

    private fun waitForState(expected: String, timeoutMillis: Long = 10_000) {
        composeRule.waitUntil(timeoutMillis) {
            val nodes = composeRule.onAllNodesWithTag("focus_state_label").fetchSemanticsNodes()
            nodes.size == 1 &&
                nodes.first().config[SemanticsProperties.Text].joinToString("") { it.text } == expected
        }
    }

    private fun textOf(tag: String): String =
        composeRule.onNodeWithTag(tag)
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString("") { it.text }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
