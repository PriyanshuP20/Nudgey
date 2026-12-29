package com.littlebridge.nudgey.focus.notification

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.toArgb
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyThemeBundles
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.ThemeStore
import org.koin.core.context.GlobalContext

/**
 * Resolves the accent color for notification surfaces **at build time**
 * (task_10 D-15): every notification is constructed on-device right before it
 * is posted (alarm fire, session tick, FCM arrival), so scheduled
 * notifications automatically wear the theme current at delivery time.
 *
 * Falls back to the Forest default when Koin is unavailable (defensive; the
 * Application initializes Koin before any receiver/service runs).
 */
internal fun currentNotificationThemeId(context: Context): ThemeId {
    val raw = runCatching { GlobalContext.get().get<ThemeStore>().load() }.getOrNull()
    val choice = ThemeChoice.fromStored(raw)
    val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    return choice.resolve(systemDark)
}

internal fun currentNotificationAccent(context: Context): Int =
    NudgeyThemeBundles.of(currentNotificationThemeId(context)).palette.accent.toArgb()

internal fun currentNotificationIsOcean(context: Context): Boolean =
    currentNotificationThemeId(context).isOcean

internal fun currentNotificationIsFire(context: Context): Boolean =
    currentNotificationThemeId(context).isFire
