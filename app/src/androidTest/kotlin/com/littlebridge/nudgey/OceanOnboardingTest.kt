package com.littlebridge.nudgey

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.core.view.WindowCompat
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Verifies the theme-selected onboarding art and the live chrome around it:
 * Ocean/Ocean Light get the Ocean pages, Forest keeps the shipped pages, and
 * Back plus the progress indicator stay reachable on every variant.
 */
@RunWith(AndroidJUnit4::class)
class OceanOnboardingTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private var originalTheme: ThemeChoice? = null
    private val screenshotUris = mutableListOf<Uri>()

    @After
    fun tearDown() {
        val keepArtifacts = InstrumentationRegistry.getArguments()
            .getString("keep_screenshots") == "true"
        if (!keepArtifacts) {
            screenshotUris.forEach { uri ->
                runCatching { context.contentResolver.delete(uri, null, null) }
            }
        }
        screenshotUris.clear()
        runCatching {
            originalTheme?.let { GlobalContext.get().get<ThemeController>().setChoice(it) }
        }
        // Never leave the suite stuck on onboarding.
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VALUE_PROPS_SEEN, true)
            .commit()
        scenario?.close()
        scenario = null
    }

    @Test
    fun oceanOnboardingUsesOceanArtworkAndLiveChrome() {
        assertOnboarding(ThemeChoice.OCEAN, OceanPages, listOf(ForestPages))
    }

    @Test
    fun oceanLightOnboardingUsesOceanArtworkAndLiveChrome() {
        assertOnboarding(ThemeChoice.OCEAN_LIGHT, OceanPages, listOf(ForestPages))
    }

    @Test
    fun forestOnboardingKeepsForestArtworkAndLiveDots() {
        assertOnboarding(ThemeChoice.FOREST, ForestPages, listOf(OceanPages))
    }

    @Test
    fun fireOnboardingUsesFireArtworkAndLiveDots() {
        // Ember pages carry no baked chrome: the live dots must always show,
        // and neither the Forest nor the Ocean pack may leak through.
        assertOnboarding(ThemeChoice.FIRE, FirePages, listOf(ForestPages, OceanPages))
    }

    @Test
    fun goalStepUsesThemedBackdropAndArtwork() {
        listOf(ThemeChoice.FOREST to "forest", ThemeChoice.OCEAN to "ocean").forEach { (choice, label) ->
            context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit()
            val controller = GlobalContext.get().get<ThemeController>()
            if (originalTheme == null) originalTheme = controller.choice.value
            controller.setChoice(choice)
            scenario = ActivityScenario.launch(MainActivity::class.java)

            waitForTag("onboarding_continue")
            click("onboarding_continue")
            click("onboarding_continue")
            click("onboarding_continue")
            waitForTag("onboarding_goal_step")
            scenario?.onActivity { activity ->
                val controller = WindowCompat.getInsetsController(
                    activity.window,
                    activity.window.decorView,
                )
                assertEquals(
                    "status bar icon polarity for $label",
                    choice == ThemeChoice.OCEAN,
                    controller.isAppearanceLightStatusBars,
                )
            }
            // Captured before selection so the artifact matches the reference art.
            scenario?.onActivity { activity ->
                val view = activity.window.decorView
                val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(bitmap))
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, "goal_$label.png")
                    put(MediaStore.Downloads.MIME_TYPE, "image/png")
                    put(MediaStore.Downloads.RELATIVE_PATH, "Download/NudgeyUi")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                uri?.let { target ->
                    screenshotUris += target
                    context.contentResolver.openOutputStream(target)?.use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    }
                }
            }
            waitForTag("onboarding_goal_backdrop")
            OnboardingGoal.entries.forEach { goal ->
                waitForTag("onboarding_goal_art_${goal.name.lowercase()}")
            }
            composeRule.onNodeWithTag("onboarding_goal_continue", useUnmergedTree = true)
                .assertIsNotEnabled()

            click("onboarding_goal_${OnboardingGoal.BUILD_HABIT.name.lowercase()}")
            composeRule.onNodeWithTag("onboarding_goal_continue", useUnmergedTree = true)
                .assertIsEnabled()
            scenario?.close()
            scenario = null
        }
    }

    @Test
    fun fireGoalStepUsesDarkScrimAndLightStatusBarIcons() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val controller = GlobalContext.get().get<ThemeController>()
        if (originalTheme == null) originalTheme = controller.choice.value
        controller.setChoice(ThemeChoice.FIRE)
        scenario = ActivityScenario.launch(MainActivity::class.java)

        waitForTag("onboarding_continue")
        repeat(3) { click("onboarding_continue") }
        waitForTag("onboarding_goal_step")
        // Fire's goal step paints the Ember UPDATE_HERO backdrop under a dark scrim.
        waitForTag("onboarding_goal_backdrop")
        scenario?.onActivity { activity ->
            val controller = WindowCompat.getInsetsController(
                activity.window,
                activity.window.decorView,
            )
            assertFalse(
                "Fire goal step must keep light status-bar icons on dark art",
                controller.isAppearanceLightStatusBars,
            )
        }
        OnboardingGoal.entries.forEach { goal ->
            waitForTag("onboarding_goal_art_${goal.name.lowercase()}")
        }
        composeRule.onNodeWithTag("onboarding_goal_continue", useUnmergedTree = true)
            .assertIsNotEnabled()
        click("onboarding_goal_${OnboardingGoal.BUILD_HABIT.name.lowercase()}")
        composeRule.onNodeWithTag("onboarding_goal_continue", useUnmergedTree = true)
            .assertIsEnabled()
    }

    @Test
    fun firstSessionUsesThemedBackdropForOceanAndForest() {
        listOf(
            ThemeChoice.OCEAN to "ocean",
            ThemeChoice.FOREST to "forest",
            ThemeChoice.DARK to "charcoal",
        ).forEach { (choice, label) ->
            context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit()
            val controller = GlobalContext.get().get<ThemeController>()
            if (originalTheme == null) originalTheme = controller.choice.value
            controller.setChoice(choice)
            scenario = ActivityScenario.launch(MainActivity::class.java)

            waitForTag("onboarding_continue")
            repeat(3) { click("onboarding_continue") }
            waitForTag("onboarding_goal_step")
            click("onboarding_goal_${OnboardingGoal.LESS_FOCUS.name.lowercase()}")
            click("onboarding_goal_continue")
            waitForTag("premium_first_session")
            waitForTag("first_session_backdrop")
            composeRule.onNodeWithTag("first_session_backdrop", useUnmergedTree = true)
                .assertIsDisplayed()

            scenario?.onActivity { activity ->
                val view = activity.window.decorView
                val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(bitmap))
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, "first_session_$label.png")
                    put(MediaStore.Downloads.MIME_TYPE, "image/png")
                    put(MediaStore.Downloads.RELATIVE_PATH, "Download/NudgeyUi")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                uri?.let { target ->
                    screenshotUris += target
                    context.contentResolver.openOutputStream(target)?.use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    }
                }
            }
            scenario?.close()
            scenario = null
        }
    }

    @Test
    fun fireFirstSessionUsesFireBackdrop() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val controller = GlobalContext.get().get<ThemeController>()
        if (originalTheme == null) originalTheme = controller.choice.value
        controller.setChoice(ThemeChoice.FIRE)
        scenario = ActivityScenario.launch(MainActivity::class.java)

        waitForTag("onboarding_continue")
        repeat(3) { click("onboarding_continue") }
        waitForTag("onboarding_goal_step")
        click("onboarding_goal_${OnboardingGoal.LESS_FOCUS.name.lowercase()}")
        click("onboarding_goal_continue")
        waitForTag("premium_first_session")
        waitForTag("first_session_backdrop")
        composeRule.onNodeWithTag("first_session_backdrop", useUnmergedTree = true)
            .assertIsDisplayed()
        // Ember's card is the dark volcanic-glass branch with the flame badge;
        // Forest/Ocean keep their light card and sun badge.
        waitForTag("first_session_fire_badge")
        composeRule.onNodeWithTag("premium_first_session_card", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun backDismissesGoalStepInsteadOfScrollingThePager() {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val controller = GlobalContext.get().get<ThemeController>()
        originalTheme = controller.choice.value
        controller.setChoice(ThemeChoice.OCEAN)
        scenario = ActivityScenario.launch(MainActivity::class.java)

        waitForTag("onboarding_continue")
        click("onboarding_continue")
        click("onboarding_continue")
        click("onboarding_continue")
        waitForTag("onboarding_goal_step")

        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("onboarding_goal_step", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
        waitForTag("onboarding_art_3_${R.drawable.nudgey_value_prop_ocean_3}")
        composeRule.onNodeWithTag("onboarding_continue", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    private fun assertOnboarding(
        choice: ThemeChoice,
        expectedPages: List<Int>,
        unexpectedPages: List<List<Int>>,
    ) {
        context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val controller = GlobalContext.get().get<ThemeController>()
        originalTheme = controller.choice.value
        controller.setChoice(choice)
        scenario = ActivityScenario.launch(MainActivity::class.java)

        // Match ValuePropositionScreen: Ocean hides the live dots only while
        // the baked ones are still inside the visible Crop/TopCenter area.
        // Forest and Ember always show the live pill.
        val liveDotsExpected = if (choice == ThemeChoice.FOREST || choice == ThemeChoice.FIRE) {
            true
        } else {
            var aspect = 1f
            scenario?.onActivity {
                val config = it.resources.configuration
                aspect = config.screenWidthDp.toFloat() /
                    config.screenHeightDp.coerceAtLeast(1)
            }
            aspect > 0.75f
        }

        assertPage(
            page = 1,
            expectedPages[0],
            unexpectedPages.mapNotNull { it.getOrNull(0) },
            liveDotsExpected,
        )
        waitForTag("onboarding_skip")
        waitForTag("onboarding_continue")

        click("onboarding_continue")
        assertPage(
            page = 2,
            expectedPages[1],
            unexpectedPages.mapNotNull { it.getOrNull(1) },
            liveDotsExpected,
        )
        waitForTag("onboarding_back")
        composeRule.onNodeWithTag("onboarding_back", useUnmergedTree = true)
            .assertIsDisplayed()

        click("onboarding_continue")
        assertPage(
            page = 3,
            expectedPages[2],
            unexpectedPages.mapNotNull { it.getOrNull(2) },
            liveDotsExpected,
        )
    }

    private fun assertPage(
        page: Int,
        expectedId: Int,
        unexpectedIds: List<Int>,
        liveDotsExpected: Boolean,
    ) {
        val expectedTag = "onboarding_art_${page}_$expectedId"
        waitForTag(expectedTag)
        composeRule.onNodeWithTag(expectedTag, useUnmergedTree = true)
            .assertIsDisplayed()
        unexpectedIds.forEach { unexpectedId ->
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithTag(
                    "onboarding_art_${page}_$unexpectedId",
                    useUnmergedTree = true,
                ).fetchSemanticsNodes().isEmpty()
            }
        }
        val dotsPresent = composeRule
            .onAllNodesWithTag("onboarding_page_dots", useUnmergedTree = true)
            .fetchSemanticsNodes()
            .isNotEmpty()
        assertEquals("live dots on page $page", liveDotsExpected, dotsPresent)
    }

    private fun click(tag: String) {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true).performClick()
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

        val OceanPages = listOf(
            R.drawable.nudgey_value_prop_ocean_1,
            R.drawable.nudgey_value_prop_ocean_2,
            R.drawable.nudgey_value_prop_ocean_3,
        )
        val ForestPages = listOf(
            R.drawable.nudgey_value_prop_1,
            R.drawable.nudgey_value_prop_2,
            R.drawable.nudgey_value_prop_3,
        )
        val FirePages = listOf(
            R.drawable.nudgey_value_prop_fire_1,
            R.drawable.nudgey_value_prop_fire_2,
            R.drawable.nudgey_value_prop_fire_3,
        )
    }
}
