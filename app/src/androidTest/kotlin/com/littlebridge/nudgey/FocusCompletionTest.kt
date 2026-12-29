package com.littlebridge.nudgey

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/**
 * Completion is reached after a real timer or a foreground-service completion.
 * This test seeds a pending completion in the real repository and verifies the
 * Ocean completion surface renders and can be captured for visual review.
 */
@RunWith(AndroidJUnit4::class)
class FocusCompletionTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalPreferences: FocusPreferences? = null
    private var originalTheme: ThemeChoice? = null

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        runCatching {
            val koin = GlobalContext.get()
            originalTheme?.let { koin.get<ThemeController>().setChoice(it) }
            originalPreferences?.let { preferences ->
                runBlocking {
                    koin.get<FocusPreferencesRepository>().save(preferences)
                }
            }
        }
        originalPreferences = null
        originalTheme = null
    }

    @Test
    fun pendingCompletionRendersCompletionSurface() {
        seedPendingCompletion()

        launchOnboardedApp()
        waitForTag("focus_completion")
        composeRule.onNodeWithTag("focus_completion").assertIsDisplayed()

        val target = File(context.filesDir, "focus_completion.png")
        FileOutputStream(target).use { output ->
            composeRule.onRoot().captureToImage().asAndroidBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, output)
        }

        acknowledgePendingCompletion()
    }

    @Test
    fun firePendingCompletionRendersCelebration() {
        seedPendingCompletion()

        launchOnboardedApp(clickStart = false)
        val themeController = GlobalContext.get().get<ThemeController>()
        originalTheme = themeController.choice.value
        themeController.setChoice(ThemeChoice.FIRE)
        waitForTag("home_identity_accent")
        composeRule.onNodeWithTag("home_start_focus").performClick()

        waitForTag("focus_completion")
        waitForTag("fire_completion_glow")
        composeRule.onNodeWithTag("fire_completion_glow", useUnmergedTree = true)
            .assertIsDisplayed()

        val target = File(context.filesDir, "fire_focus_completion.png")
        FileOutputStream(target).use { output ->
            composeRule.onRoot().captureToImage().asAndroidBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, output)
        }

        acknowledgePendingCompletion()
    }

    private fun seedPendingCompletion() {
        val koin = GlobalContext.get()
        val repository = koin.get<FocusRepository>()
        val preferencesRepository = koin.get<FocusPreferencesRepository>()
        runBlocking {
            originalPreferences = preferencesRepository.load()
            preferencesRepository.save(
                originalPreferences!!.copy(autoStartBreak = false),
            )
            koin.get<FocusSessionManager>().cancel()
            koin.get<BreakSessionManager>().clear()
            while (true) {
                val pending = repository.latestUnacknowledgedCompletion() ?: break
                repository.acknowledgeCompletion(pending.id)
            }
            val now = System.currentTimeMillis()
            repository.completeSession(
                CompletedFocusSession(
                    id = "test-completion-$now",
                    durationMillis = 25 * 60_000L,
                    startedAtEpochMillis = now - 25 * 60_000L,
                    completedAtEpochMillis = now,
                    completedEpochDay = LocalDate.now().toEpochDay(),
                ),
            )
        }
    }

    private fun acknowledgePendingCompletion() {
        runBlocking {
            val repository = GlobalContext.get().get<FocusRepository>()
            repository.latestUnacknowledgedCompletion()?.let {
                repository.acknowledgeCompletion(it.id)
            }
        }
    }

    private fun launchOnboardedApp(clickStart: Boolean = true) {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        if (clickStart) {
            composeRule.onNodeWithTag("home_start_focus").performClick()
        }
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val ONBOARDING_PREFS = "nudgey_onboarding"
        const val KEY_VALUE_PROPS_SEEN = "value_props_seen"
    }
}
