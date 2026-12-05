package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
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
 * Ember's ambient field is theme-level: it appears on app screens under the
 * Fire identity and nowhere else. Mirrors [ThemeAmbientBubblesTest] so a
 * missing theme branch fails loudly instead of silently drawing Forest/Ocean
 * art under the Ember palette.
 */
@RunWith(AndroidJUnit4::class)
class FireAmbientEmbersTest {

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
        scenario?.close()
        scenario = null
    }

    @Test
    fun embersFollowTheFireTheme() {
        launchApp()
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value

        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("theme_ambient_embers")
        composeRule.onNodeWithTag("theme_ambient_embers", useUnmergedTree = true)
            .assertIsDisplayed()

        themeController.setChoice(ThemeChoice.FOREST)
        waitForTagAbsent("theme_ambient_embers")

        themeController.setChoice(ThemeChoice.OCEAN)
        waitForTagAbsent("theme_ambient_embers")

        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("theme_ambient_embers")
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
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
