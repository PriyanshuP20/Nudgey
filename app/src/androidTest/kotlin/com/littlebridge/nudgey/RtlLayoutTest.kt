package com.littlebridge.nudgey

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.LayoutDirection
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavItem
import com.littlebridge.nudgey.core.designsystem.component.NudgeyNavigationRail
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import org.junit.Rule
import org.junit.Test

class RtlLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun navigationRailKeepsLabelledTargetsInRtl() {
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    NudgeyNavigationRail(
                        items = listOf(
                            NudgeyBottomNavItem(
                                id = "home",
                                route = "home",
                                label = "Home",
                                icon = Icons.Outlined.Home,
                            ),
                            NudgeyBottomNavItem(
                                id = "settings",
                                route = "settings",
                                label = "Settings",
                                icon = Icons.Outlined.Settings,
                            ),
                        ),
                        selectedRoute = "home",
                        onSelect = {},
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("Home").assertExists()
        composeRule.onNodeWithContentDescription("Settings").assertExists()
    }
}
