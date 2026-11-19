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

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        originalPreferences?.let { preferences ->
            runCatching {
                runBlocking {
                    GlobalContext.get().get<FocusPreferencesRepository>().save(preferences)
                }
            }
        }
        originalPreferences = null
    }

    @Test
    fun pendingCompletionRendersCompletionSurface() {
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

        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForTag("home_start_focus")
        composeRule.onNodeWithTag("home_start_focus").performClick()
        waitForTag("focus_completion")
        composeRule.onNodeWithTag("focus_completion").assertIsDisplayed()

        val target = File(context.filesDir, "focus_completion.png")
        FileOutputStream(target).use { output ->
            composeRule.onRoot().captureToImage().asAndroidBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, output)
        }

        runBlocking {
            repository.latestUnacknowledgedCompletion()?.let {
                repository.acknowledgeCompletion(it.id)
            }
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
