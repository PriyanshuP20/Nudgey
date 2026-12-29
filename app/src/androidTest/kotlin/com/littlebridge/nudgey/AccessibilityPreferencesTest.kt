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
        val preferences = GlobalContext.get().get<MotionPreferences>()
        originalReduceMotion = preferences.reduceMotion.value
        originalHaptics = preferences.hapticsEnabled.value
        // Ambient Compose animations keep the test clock busy; stabilize on
        // reduced motion for the run and restore the original value at the end.
        if (originalReduceMotion == false) {
            preferences.setReduceMotion(true)
        }
        waitForTag("home_start_focus")
        val targetReduceMotion = !(preferences.reduceMotion.value)
        val targetHaptics = !originalHaptics!!

        clickTag("nav_settings")
        waitForTag("settings_accessibility")
        clickTag("settings_accessibility")
        waitForTag("settings_reduce_motion")

        // Toggle haptics both ways while motion stays reduced.
        clickTag("settings_haptics")
        composeRule.waitUntil(10_000) { preferences.hapticsEnabled.value == targetHaptics }
        assertTrue(preferences.hapticsEnabled.value == targetHaptics)
        clickTag("settings_haptics")
        composeRule.waitUntil(10_000) { preferences.hapticsEnabled.value == originalHaptics }
        assertEquals(originalHaptics, preferences.hapticsEnabled.value)

        // Reduce motion is the last UI toggle: once it turns off, Settings'
        // ambient animations resume and waiting for Compose idle would hang.
        clickTagWithoutIdleWait("settings_reduce_motion")
        composeRule.waitUntil(10_000) { preferences.reduceMotion.value == targetReduceMotion }
        assertTrue(preferences.reduceMotion.value == targetReduceMotion)
        // Restore through the controller so the test leaves the app's original
        // motion state (and stops ambient animations before teardown).
        preferences.setReduceMotion(originalReduceMotion!!)
        assertEquals(originalReduceMotion, preferences.reduceMotion.value)
    }

    private fun clickTag(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
    }

    private fun clickTagWithoutIdleWait(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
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
