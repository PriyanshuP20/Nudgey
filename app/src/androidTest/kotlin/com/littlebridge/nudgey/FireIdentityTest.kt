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
 * Ember owns its own identity ornaments: a flame accent on Home and an ember
 * trail on the Focus timer. Forest must never show the Fire tags, and Fire must
 * never fall back to the Forest leaf.
 */
@RunWith(AndroidJUnit4::class)
class FireIdentityTest {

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
    fun fireShowsFlameOnHomeAndEmberTrailOnFocus() {
        launchApp()
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value

        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("home_identity_accent")
        composeRule.onNodeWithTag("home_identity_accent", useUnmergedTree = true)
            .assertIsDisplayed()

        // Forest keeps its leaf and must not inherit the Fire tag.
        themeController.setChoice(ThemeChoice.FOREST)
        waitForTagAbsent("home_identity_accent")

        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("home_identity_accent")

        composeRule.onNodeWithTag("home_start_focus").performClick()
        waitForTag("focus_timer_ring")
        waitForTag("focus_identity_ornament")
        composeRule.onNodeWithTag("focus_identity_ornament", useUnmergedTree = true)
            .assertIsDisplayed()

        // Switching back to Forest removes the ember ornament, not the ring.
        themeController.setChoice(ThemeChoice.FOREST)
        waitForTagAbsent("focus_identity_ornament")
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
