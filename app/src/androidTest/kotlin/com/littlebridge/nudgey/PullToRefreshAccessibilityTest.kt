package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pull-to-refresh must be reachable without the gesture: TalkBack users get a
 * "Refresh" custom action on the container. Muscle-memory pulls are covered by
 * the view-model guard tested in the feature module.
 */
@RunWith(AndroidJUnit4::class)
class PullToRefreshAccessibilityTest {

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
    fun notificationsExposeRefreshAction() {
        launchApp()

        composeRule.onNodeWithContentDescription("Notifications", substring = true).performClick()
        waitForTag("notifications_screen")
        assertRefreshAction()

        back()
        waitForTag("home_start_focus")
    }

    @Test
    fun progressExposesRefreshAction() {
        launchApp()

        node("nav_progress").performClick()
        waitForTag("progress_date_chip")
        assertRefreshAction()
    }

    private fun assertRefreshAction() {
        waitForTag("pull_to_refresh")
        node("pull_to_refresh").assert(
            SemanticsMatcher("exposes a Refresh custom accessibility action") { semantics ->
                semantics.config.getOrNull(SemanticsActions.CustomActions)
                    ?.any { it.label == "Refresh" } == true
            },
        )
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
    }

    private fun back() {
        scenario!!.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
    }

    private fun node(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true)

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
