package com.littlebridge.nudgey

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The system animator scales are observed at runtime; changing them must update
 * reduced-motion consumers without restarting the app.
 */
@RunWith(AndroidJUnit4::class)
class ReducedMotionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @After
    fun restoreAnimatorScales() {
        setScale("animator_duration_scale", "1")
        setScale("transition_animation_scale", "1")
        setScale("window_animation_scale", "1")
    }

    @Test
    fun animatorScaleChangeUpdatesAtRuntime() {
        setScale("animator_duration_scale", "1")
        setScale("transition_animation_scale", "1")
        setScale("window_animation_scale", "1")

        composeRule.setContent {
            val reduced = rememberReduceMotion()
            Text(if (reduced) "reduced" else "full")
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("full").fetchSemanticsNodes().isNotEmpty()
        }

        setScale("animator_duration_scale", "0")

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("reduced").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun setScale(name: String, value: String) {
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("settings put global $name $value")
            .close()
    }
}
