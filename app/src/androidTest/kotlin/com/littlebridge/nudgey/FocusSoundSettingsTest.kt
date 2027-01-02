package com.littlebridge.nudgey

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** The sound choice and volume must survive leaving the Focus Mode screen. */
@RunWith(AndroidJUnit4::class)
class FocusSoundSettingsTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private lateinit var preferences: FocusPreferencesRepository

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
    }

    @Test
    fun soundChoiceAndVolumePersist() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        preferences = GlobalContext.get().get<FocusPreferencesRepository>()
        val original = runBlocking { preferences.load() }

        try {
            node("nav_settings").performClick()
            waitForTag("settings_focus_mode")
            node("settings_focus_mode").performScrollTo().performClick()
            waitForTag("focus_sound_row")

            node("focus_sound_row").performScrollTo().performClick()
            waitForTag("focus_sound_rain")
            node("focus_sound_rain").performClick()
            waitForTag("focus_sound_row")
            composeRule.waitUntil(5_000) {
                runBlocking { preferences.load().focusSound == FocusSound.RAIN }
            }

            node("focus_sound_volume").performScrollTo()
                .performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
                    setProgress(0.8f)
                }
            composeRule.waitUntil(5_000) {
                runBlocking { preferences.load().focusSoundVolume in 75..85 }
            }
            assertTrue(runBlocking { preferences.load().focusSoundVolume in 75..85 })
        } finally {
            runBlocking { preferences.save(original) }
        }
    }

    @Test
    fun musicTickTockWhiteNoiseAndVibrationPersist() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        preferences = GlobalContext.get().get<FocusPreferencesRepository>()
        val original = runBlocking { preferences.load() }

        try {
            node("nav_settings").performClick()
            waitForTag("settings_focus_mode")
            node("settings_focus_mode").performScrollTo().performClick()
            waitForTag("focus_sound_row")

            listOf(
                FocusSound.EMBERS,
                FocusSound.MUSIC,
                FocusSound.TICK_TOCK,
                FocusSound.WHITE_NOISE,
            ).forEach { choice ->
                node("focus_sound_row").performScrollTo().performClick()
                waitForTag("focus_sound_${choice.name.lowercase()}")
                node("focus_sound_${choice.name.lowercase()}").performClick()
                waitForTag("focus_sound_row")
                composeRule.waitUntil(5_000) {
                    runBlocking { preferences.load().focusSound == choice }
                }
                assertTrue(runBlocking { preferences.load().focusSound == choice })
                waitForTag("focus_sound_volume")
            }

            node("focus_sound_row").performScrollTo().performClick()
            waitForTag("focus_sound_vibration")
            node("focus_sound_vibration").performClick()
            waitForTag("focus_sound_row")
            composeRule.waitUntil(5_000) {
                runBlocking { preferences.load().focusSound == FocusSound.VIBRATION }
            }
            assertTrue(runBlocking { preferences.load().focusSound == FocusSound.VIBRATION })
            node("focus_sound_vibration_note").performScrollTo()
            composeRule.onNodeWithTag("focus_sound_volume", useUnmergedTree = true)
                .assertDoesNotExist()
        } finally {
            runBlocking { preferences.save(original) }
        }
    }

    @Test
    fun focusScreenSoundControlUpdatesSoundAndVolume() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        preferences = GlobalContext.get().get<FocusPreferencesRepository>()
        val original = runBlocking { preferences.load() }

        try {
            node("home_start_focus").performClick()
            waitForTag("focus_screen")
            waitForTag("focus_sound_button")
            node("focus_sound_button").performClick()
            waitForTag("focus_sound_dialog")
            node("focus_screen_sound_rain").performClick()
            composeRule.waitUntil(5_000) {
                runBlocking { preferences.load().focusSound == FocusSound.RAIN }
            }
            node("focus_screen_sound_volume").performScrollTo()
                .performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
                    setProgress(0.8f)
                }
            composeRule.waitUntil(5_000) {
                runBlocking { preferences.load().focusSoundVolume in 75..85 }
            }
            assertTrue(runBlocking { preferences.load().focusSoundVolume in 75..85 })

            node("focus_sound_mute_button").performClick()
            composeRule.waitUntil(5_000) {
                runBlocking { preferences.load().focusSoundVolume == 0 }
            }
            node("focus_sound_mute_button").performClick()
            composeRule.waitUntil(5_000) {
                runBlocking { preferences.load().focusSoundVolume in 75..85 }
            }
            assertTrue(runBlocking { preferences.load().focusSoundVolume in 75..85 })
        } finally {
            runBlocking { preferences.save(original) }
            runCatching {
                runBlocking { GlobalContext.get().get<FocusSessionManager>().cancel() }
            }
            runCatching {
                GlobalContext.get().get<FocusSystemController>().stopFocusReminder()
            }
        }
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
