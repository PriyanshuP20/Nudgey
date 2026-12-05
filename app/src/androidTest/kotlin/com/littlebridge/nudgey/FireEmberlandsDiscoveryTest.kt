package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Emberlands is the Fire world layer for Activities and App Limits. Fire must
 * show its discovery scene and Sol companion (Activities) and the ancient gate
 * (App Limits), while Forest keeps the existing leaf treatment with no
 * Emberlands overlays. App Limits is behind the app-gate flag, so the test
 * enables a debug override and clears it again in teardown.
 */
@RunWith(AndroidJUnit4::class)
class FireEmberlandsDiscoveryTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalTheme: ThemeChoice? = null

    @After
    fun tearDown() {
        runCatching {
            GlobalContext.get().get<FeatureFlags>().clearOverride(Feature.APP_GATE)
        }
        runCatching {
            originalTheme?.let { GlobalContext.get().get<ThemeController>().setChoice(it) }
        }
        runCatching { scenario?.close() }
        scenario = null
    }

    @Test
    fun fireUsesEmberlandsOnActivitiesAndAppLimits() {
        launchApp()
        val koin = GlobalContext.get()
        val themeController = koin.get<ThemeController>()
        originalTheme = themeController.choice.value
        koin.get<FeatureFlags>().setOverride(Feature.APP_GATE, true)

        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("home_see_all_activities")
        clickTag("home_see_all_activities")

        waitForTag("activity_landing")
        waitForTag("activity_emberlands_scene")
        node("activity_emberlands_scene").assertIsDisplayed()
        waitForTag("activity_ember_spirit_recommendation")
        node("activity_ember_spirit_recommendation").assertIsDisplayed()

        // Forest keeps its existing hero and must not inherit Emberlands layers.
        themeController.setChoice(ThemeChoice.FOREST)
        waitForTagAbsent("activity_emberlands_scene")
        waitForTagAbsent("activity_ember_spirit_recommendation")
        waitForTag("activity_landing_list")

        // The Fire featured card gets its own static Emberlands plate; Forest
        // must fall back to the existing themed activity art.
        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("activity_emberlands_scene")
        composeRule.onNodeWithTag("activity_landing_list", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("activity_featured"))
        waitForTag("emberlands_featured_activity_scene")
        node("emberlands_featured_activity_scene").assertIsDisplayed()
        themeController.setChoice(ThemeChoice.FOREST)
        waitForTagAbsent("emberlands_featured_activity_scene")
        waitForTag("activity_landing_list")

        // Back to Home, then App Limits through the discovery card.
        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForTag("home_see_all_activities")
        waitForTag("home_app_limits")
        clickTag("home_app_limits")

        waitForTag("app_limits_back")
        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("app_limits_emberlands_scene")
        node("app_limits_emberlands_scene").assertIsDisplayed()

        // The scene is decoration: switching it off leaves the controls intact.
        themeController.setChoice(ThemeChoice.FOREST)
        waitForTagAbsent("app_limits_emberlands_scene")
        node("app_limits_back").assertExists()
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
        node(tag).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    private fun node(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true)

    private fun waitForTag(tag: String, timeoutMillis: Long = 20_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private fun waitForTagAbsent(tag: String, timeoutMillis: Long = 10_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
