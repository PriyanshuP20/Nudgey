package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.common.MotionPreferences
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * The in-app motion and haptics preferences must round-trip through the
 * controller and survive the Settings screen.
 */
@RunWith(AndroidJUnit4::class)
class AccessibilityPreferencesTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalReduceMotion: Boolean? = null
    private var originalHaptics: Boolean? = null

    @After
    fun tearDown() {
        runCatching {
            val preferences = GlobalContext.get().get<MotionPreferences>()
            originalReduceMotion?.let(preferences::setReduceMotion)
            originalHaptics?.let(preferences::setHapticsEnabled)
        }
        scenario?.close()
        scenario = null
    }

    @Test
    fun reduceMotionAndHapticsTogglePersistInController() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")

        val preferences = GlobalContext.get().get<MotionPreferences>()
        originalReduceMotion = preferences.reduceMotion.value
        originalHaptics = preferences.hapticsEnabled.value
        val targetReduceMotion = !originalReduceMotion!!
        val targetHaptics = !originalHaptics!!

        clickTag("nav_settings")
        waitForTag("settings_reduce_motion")
        clickTag("settings_reduce_motion")
        composeRule.waitUntil(10_000) { preferences.reduceMotion.value == targetReduceMotion }
        assertTrue(preferences.reduceMotion.value == targetReduceMotion)

        clickTag("settings_haptics")
        composeRule.waitUntil(10_000) { preferences.hapticsEnabled.value == targetHaptics }
        assertTrue(preferences.hapticsEnabled.value == targetHaptics)

        // Toggle both back and verify the controller follows.
        clickTag("settings_reduce_motion")
        composeRule.waitUntil(10_000) { preferences.reduceMotion.value == originalReduceMotion }
        clickTag("settings_haptics")
        composeRule.waitUntil(10_000) { preferences.hapticsEnabled.value == originalHaptics }
        assertEquals(originalReduceMotion, preferences.reduceMotion.value)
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

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
