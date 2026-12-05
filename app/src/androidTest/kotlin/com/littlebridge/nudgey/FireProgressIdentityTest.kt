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
 * Ember owns the Progress and Missions ornaments: the rising-ember Progress
 * hero and the ember/basalt Missions hero each expose their Fire-only tag.
 * Forest/Ocean keep their own branches; this file only proves the Fire surfaces.
 */
@RunWith(AndroidJUnit4::class)
class FireProgressIdentityTest {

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
    fun fireShowsEmberOrnamentOnProgress() {
        launchApp()
        setFireTheme()

        composeRule.onNodeWithTag("nav_progress").performClick()
        waitForTag("progress_identity_ornament")
        composeRule.onNodeWithTag("progress_identity_ornament", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun fireShowsEmberOrnamentOnMissions() {
        launchApp()
        setFireTheme()

        composeRule.onNodeWithTag("nav_missions").performClick()
        waitForTag("missions_identity_ornament")
        composeRule.onNodeWithTag("missions_identity_ornament", useUnmergedTree = true)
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

    private fun setFireTheme() {
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value
        themeController.setChoice(ThemeChoice.FIRE)
        composeRule.waitForIdle()
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 30_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
