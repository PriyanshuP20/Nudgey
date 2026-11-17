package com.littlebridge.nudgey

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Minimal end-to-end launch gate: the production activity must reach RESUMED
 * without crashing. Run with `./gradlew :app:connectedDebugAndroidTest`.
 */
@RunWith(AndroidJUnit4::class)
class AppLaunchTest {
    @Test
    fun appLaunchesWithoutFinishing() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse("MainActivity finished during launch", activity.isFinishing)
            }
        }
    }
}
