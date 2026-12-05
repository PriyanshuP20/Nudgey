package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * The Fire identity renders the Emberlands world on Home and Focus: the
 * volcanic backdrop and its fire-spirit companion on Home, and the sanctuary
 * backdrop behind the timer ring on Focus. Non-Fire themes keep their existing
 * backdrops.
 */
@RunWith(AndroidJUnit4::class)
class EmberlandsHomeFocusTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalTheme: ThemeChoice? = null

    @After
    fun tearDown() {
        runCatching {
            originalTheme?.let { GlobalContext.get().get<ThemeController>().setChoice(it) }
        }
        runCatching { scenario?.close() }
        scenario = null
    }

    @Test
    fun fireRendersEmberlandsHomeAndFocus() {
        launchApp()
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value

        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("emberlands_scene_home")
        composeRule.onNodeWithTag("emberlands_scene_home", useUnmergedTree = true)
            .assertIsDisplayed()
        waitForTag("home_emberlands_companion")
        waitForTag("home_identity_accent")

        composeRule.onNodeWithTag("home_start_focus").performClick()
        waitForTag("emberlands_scene_focus")
        composeRule.onNodeWithTag("emberlands_scene_focus", useUnmergedTree = true)
            .assertIsDisplayed()
        waitForTag("focus_timer_ring")
        waitForTag("focus_identity_ornament")

        // Forest must not inherit the Emberlands world.
        themeController.setChoice(ThemeChoice.FOREST)
        waitForTagAbsent("emberlands_scene_focus")
        composeRule.onNodeWithTag("focus_timer_ring", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    private fun launchApp() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
    }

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
