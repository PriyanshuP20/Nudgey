package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.feature.activities.session.ActivitySessionManager
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Geometry checks for the 48 dp minimum interactive target. These use real
 * semantics bounds, not screenshot estimates.
 */
@RunWith(AndroidJUnit4::class)
class AccessibilityTargetTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val density = InstrumentationRegistry.getInstrumentation()
        .targetContext.resources.displayMetrics.density
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        runCatching {
            runBlocking {
                val koin = GlobalContext.get()
                koin.get<FocusSessionManager>().cancel()
                koin.get<BreakSessionManager>().clear()
                koin.get<ActivitySessionManager>().cancel()
            }
        }
    }

    @Test
    fun focusAndNavigationTargetsMeetMinimum() {
        launchApp()

        assertMinTarget("home_start_focus")
        assertMinTarget("nav_home")
        assertMinTarget("nav_settings")

        node("home_start_focus").performClick()
        waitForTag("focus_screen")
        assertMinTarget("focus_close")
        assertMinTarget("focus_pause_resume")
        node("focus_pause_resume").performClick()
        waitForNoTag("focus_intention_card")

        node("focus_close").performClick()
        waitForTag("dialog_close")
        assertMinTarget("dialog_close")
        node("focus_dialog_dismiss").performClick()
        waitForNoTag("dialog_close")
    }

    @Test
    fun settingsAndMissionsTargetsMeetMinimum() {
        launchApp()

        node("nav_settings").performClick()
        waitForTag("settings_search")
        assertMinTarget("settings_search")
        node("settings_appearance").performScrollTo()
        assertMinTarget("settings_appearance")

        node("nav_missions").performClick()
        waitForTag("missions_help")
        assertMinTarget("missions_help")
    }

    @Test
    fun calendarAndDateChipTargetsMeetMinimum() {
        launchApp()

        node("nav_progress").performClick()
        waitForTag("progress_date_chip")
        assertMinTarget("progress_date_chip")

        // A global sync banner can push Field Notes below the fold; reveal the
        // tab before clicking so the click is not a no-op.
        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("progress_tab_streak"))
        node("progress_tab_streak").performClick()
        composeRule.waitForIdle()
        // Field Notes analytics sit below the living-world hero, so scroll the
        // control into the viewport before measuring its real bounds.
        composeRule.onNodeWithTag("progress_scroll", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("calendar_arrow"))
        assertMinTarget("calendar_arrow")
    }

    @Test
    fun activityFavoriteTargetMeetsMinimum() {
        launchApp()

        // The home card can sit at the bottom edge; scroll it into view so the
        // tap cannot land outside the window.
        node("home_see_all_activities").performScrollTo().performClick()
        waitForTag("activity_landing_list")
        // The clearing puts the crest, choices and trails above the quest, so
        // scroll the quest into the composed viewport before waiting on it.
        composeRule.onNodeWithTag("activity_landing_list", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("activity_featured"))
        composeRule.waitForIdle()
        waitForTag("activity_featured")
        composeRule.onNodeWithTag("activity_landing_list")
            .performScrollToNode(hasTestTag("activity_favorite"))
        composeRule.waitForIdle()
        // Scrolling may leave the node laid out but just outside the viewport;
        // wait for a node with real bounds before measuring its target size.
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("activity_favorite", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .any { it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f }
        }
        assertVisibleMinTarget("activity_favorite")
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        runCatching {
            runBlocking {
                val koin = GlobalContext.get()
                koin.get<FocusSessionManager>().cancel()
                koin.get<BreakSessionManager>().clear()
                koin.get<ActivitySessionManager>().cancel()
                val repository = koin.get<FocusRepository>()
                while (true) {
                    val pending = repository.latestUnacknowledgedCompletion() ?: break
                    repository.acknowledgeCompletion(pending.id)
                }
            }
        }
    }

    private fun node(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true)

    private fun assertMinTarget(tag: String) {
        val nodes = composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("No semantics node for $tag", nodes.isNotEmpty())
        val minimumPx = 48f * density - 1f
        nodes.forEach { node ->
            val bounds = node.boundsInRoot
            assertTrue(
                "$tag target ${bounds.width}×${bounds.height}px is below 48dp " +
                    "(minimum ${minimumPx}px at density $density)",
                bounds.width >= minimumPx && bounds.height >= minimumPx,
            )
        }
    }

    /**
     * Tags on list items can have off-screen semantics nodes with zero bounds.
     * Only visible/laid-out targets are actionable, so ignore the empty ones.
     */
    private fun assertVisibleMinTarget(tag: String) {
        val nodes = composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .filter { it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f }
        assertTrue("No visible semantics node for $tag", nodes.isNotEmpty())
        val minimumPx = 48f * density - 1f
        nodes.forEach { node ->
            val bounds = node.boundsInRoot
            assertTrue(
                "$tag visible target ${bounds.width}×${bounds.height}px is below 48dp " +
                    "(minimum ${minimumPx}px at density $density)",
                bounds.width >= minimumPx && bounds.height >= minimumPx,
            )
        }
    }

    private fun hasTag(tag: String): Boolean =
        composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) { hasTag(tag) }
        composeRule.waitForIdle()
    }

    private fun waitForNoTag(tag: String, timeoutMillis: Long = 10_000) {
        composeRule.waitUntil(timeoutMillis) { !hasTag(tag) }
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
