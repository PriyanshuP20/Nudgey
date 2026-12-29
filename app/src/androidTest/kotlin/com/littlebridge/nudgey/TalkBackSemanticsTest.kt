package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * TalkBack parity checks for chart bars, calendar days, Tide Garden stages,
 * and the focus timer ring. These assert the semantics TalkBack consumes.
 */
@RunWith(AndroidJUnit4::class)
class TalkBackSemanticsTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalTheme: ThemeChoice? = null

    @After
    fun tearDown() {
        runCatching {
            originalTheme?.let { GlobalContext.get().get<ThemeController>().setChoice(it) }
            runBlocking {
                GlobalContext.get().get<com.littlebridge.nudgey.feature.focus.session.FocusSessionManager>().cancel()
            }
        }
        scenario?.close()
        scenario = null
    }

    @Test
    fun progressGardenAndFocusExposeTalkBackState() {
        launchApp()
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value
        themeController.setChoice(ThemeChoice.OCEAN)

        clickTag("nav_progress")
        waitForTag("progress_tide_garden")
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodes(
                SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
                useUnmergedTree = true,
            ).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("progress_tab_streak"))
        clickTag("progress_tab_streak")
        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("streak_today"))
        waitForTag("streak_today")
        composeRule.onNodeWithTag("streak_today", useUnmergedTree = true).assert(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.StateDescription),
        )

        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("progress_tab_overview"))
        clickTag("progress_tab_overview")
        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("progress_tide_garden"))
        clickTag("progress_tide_garden")
        waitForTag("garden_stage_0")
        composeRule.onNodeWithTag("garden_stage_0", useUnmergedTree = true).assert(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.StateDescription),
        )
        composeRule.onNodeWithContentDescription("Back").performClick()
        waitForNoTag("garden_stage_0")

        clickTag("nav_home")
        waitForTag("home_start_focus")
        clickTag("home_start_focus")
        waitForTag("focus_timer_ring")
        composeRule.onNodeWithTag("focus_timer_ring", useUnmergedTree = true)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        clickTag("focus_pause_resume")
        waitForNoTag("focus_intention_card")
        clickTag("focus_close")
        waitForTag("dialog_close")
        clickTag("focus_dialog_dismiss")
        waitForNoTag("dialog_close")
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
    }

    private fun clickTag(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 20_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private fun waitForNoTag(tag: String, timeoutMillis: Long = 10_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
