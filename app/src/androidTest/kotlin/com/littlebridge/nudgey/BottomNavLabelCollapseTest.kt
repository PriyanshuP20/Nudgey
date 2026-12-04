package com.littlebridge.nudgey

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavItem
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavigationBar
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import org.junit.Rule
import org.junit.Test

/**
 * Pins the accessibility contract of the icon-only collapse: dropping the label
 * Text must not drop the tab's accessible name or its selected state.
 */
class BottomNavLabelCollapseTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val items = listOf(
        NudgeyBottomNavItem("home", "Home", Icons.Outlined.Home, "home"),
        NudgeyBottomNavItem("missions", "Missions", Icons.Outlined.TrackChanges, "missions"),
        NudgeyBottomNavItem("progress", "Progress", Icons.Outlined.BarChart, "progress"),
        NudgeyBottomNavItem("settings", "Settings", Icons.Outlined.Settings, "settings"),
    )

    @Test
    fun collapsedNavKeepsAccessibleNameAndSelection() {
        composeRule.setContent {
            val density = LocalDensity.current
            AppTheme(ThemeChoice.FOREST) {
                // 2x font scale trips the documented ceiling, so the bar is
                // icon-only regardless of window width or system insets.
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, fontScale = 2f),
                ) {
                    Box(Modifier.width(320.dp)) {
                        NudgeyBottomNavigationBar(
                            items = items,
                            selectedRoute = "missions",
                            backdrop = rememberLayerBackdrop(),
                            onSelect = {},
                        )
                    }
                }
            }
        }

        // No label is drawn in the collapsed state.
        composeRule.onNodeWithText("Missions").assertDoesNotExist()

        // The accessible name and selected state survive on the tab itself.
        composeRule.onNodeWithContentDescription("Missions").assertExists()
        composeRule.onNode(hasContentDescription("Missions") and isSelected()).assertExists()

        // An icon-only bar must not keep the two-line-label height budget:
        // 76 dp bar minus 2 x 7 dp content inset.
        composeRule.onNodeWithTag("nav_home").assertHeightIsEqualTo(62.dp)
    }
}
