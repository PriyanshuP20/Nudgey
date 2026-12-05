package com.littlebridge.nudgey.focus.notification

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.designsystem.theme.FIRE_PALETTE
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyThemeBundles
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Ember/Fire notifications resolve the identity at build time: accent, small
 * icon, layouts, state artwork and timer icon all follow the persisted theme,
 * while Forest keeps the shipped defaults.
 */
@RunWith(AndroidJUnit4::class)
class FireNotificationThemeTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var originalTheme: ThemeChoice? = null

    @After
    fun tearDown() {
        originalTheme?.let { choice ->
            runCatching { GlobalContext.get().get<ThemeController>().setChoice(choice) }
        }
    }

    @Test
    fun fireThemeResolvesNotificationAccentAndSurfaces() {
        val controller = GlobalContext.get().get<ThemeController>()
        originalTheme = controller.choice.value

        controller.setChoice(ThemeChoice.FIRE)

        assertEquals(ThemeId.FIRE, currentNotificationThemeId(context))
        assertTrue(currentNotificationIsFire(context))
        assertFalse(currentNotificationIsOcean(context))
        assertEquals(FIRE_PALETTE.accent.toArgb(), currentNotificationAccent(context))

        // Small icon and the identity layouts are selected from the theme, not
        // from a hardcoded branch in the factory.
        assertEquals(R.drawable.fire_ic_focus_notification, notificationSmallIcon(ThemeId.FIRE))
        assertEquals(
            R.layout.notification_focus_collapsed_fire,
            notificationCollapsedLayout(ThemeId.FIRE),
        )
        assertEquals(
            R.layout.notification_focus_expanded_fire,
            notificationExpandedLayout(ThemeId.FIRE),
        )

        // All four focus states use Fire art so Ocean/Forest art cannot leak.
        assertEquals(
            R.drawable.fire_notif_art_active,
            notificationArt(ThemeId.FIRE, R.drawable.notif_art_active),
        )
        assertEquals(
            R.drawable.fire_notif_art_paused,
            notificationArt(ThemeId.FIRE, R.drawable.notif_art_paused),
        )
        assertEquals(
            R.drawable.fire_notif_art_break,
            notificationArt(ThemeId.FIRE, R.drawable.notif_art_break),
        )
        assertEquals(
            R.drawable.fire_notif_art_completed,
            notificationArt(ThemeId.FIRE, R.drawable.notif_art_completed),
        )

        // Timer becomes the ember mark; pause stays a state glyph. Action icons
        // deliberately remain the neutral brand set for Fire.
        assertEquals(
            R.drawable.fire_ic_notification_ember,
            notificationTimerIcon(ThemeId.FIRE, R.drawable.ic_notification_leaf),
        )
        assertEquals(
            R.drawable.fire_ic_notification_pause,
            notificationTimerIcon(ThemeId.FIRE, R.drawable.ic_notification_pause),
        )
        assertEquals(
            R.drawable.fire_ic_notification_end,
            notificationActionIcon(ThemeId.FIRE, R.drawable.ic_notification_end),
        )
    }

    @Test
    fun forestThemeKeepsShippedNotificationDefaults() {
        val controller = GlobalContext.get().get<ThemeController>()
        originalTheme = controller.choice.value

        controller.setChoice(ThemeChoice.FOREST)

        assertEquals(ThemeId.FOREST, currentNotificationThemeId(context))
        assertFalse(currentNotificationIsFire(context))
        assertFalse(currentNotificationIsOcean(context))
        assertEquals(
            NudgeyThemeBundles.of(ThemeId.FOREST).palette.accent.toArgb(),
            currentNotificationAccent(context),
        )

        assertEquals(R.drawable.ic_focus_notification, notificationSmallIcon(ThemeId.FOREST))
        assertEquals(
            R.layout.notification_focus_collapsed,
            notificationCollapsedLayout(ThemeId.FOREST),
        )
        assertEquals(
            R.layout.notification_focus_expanded,
            notificationExpandedLayout(ThemeId.FOREST),
        )
        assertEquals(
            R.drawable.notif_art_active,
            notificationArt(ThemeId.FOREST, R.drawable.notif_art_active),
        )
        assertEquals(
            R.drawable.ic_notification_leaf,
            notificationTimerIcon(ThemeId.FOREST, R.drawable.ic_notification_leaf),
        )
    }
}
