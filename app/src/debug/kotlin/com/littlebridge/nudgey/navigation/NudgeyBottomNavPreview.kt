package com.littlebridge.nudgey.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavItem
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavigationBar
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

private val previewItems = listOf(
    NudgeyBottomNavItem("home", "Home", Icons.Filled.Home, "home"),
    NudgeyBottomNavItem("missions", "Missions", Icons.Outlined.TrackChanges, "missions"),
    NudgeyBottomNavItem("progress", "Progress", Icons.Outlined.BarChart, "progress"),
    NudgeyBottomNavItem("settings", "Settings", Icons.Outlined.Settings, "settings"),
)

@Composable
private fun PreviewBar(
    selectedRoute: String,
    items: List<NudgeyBottomNavItem> = previewItems,
) {
    AppTheme(choice = ThemeChoice.FOREST) {
        val backdrop = rememberLayerBackdrop()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestNight)
                .padding(horizontal = NudgeySpacing.Small, vertical = NudgeySpacing.Medium),
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .layerBackdrop(backdrop)
                    .background(ForestNight),
            )
            NudgeyBottomNavigationBar(
                items = items,
                selectedRoute = selectedRoute,
                backdrop = backdrop,
                onSelect = {},
            )
        }
    }
}

@Preview(name = "Bottom nav — Home", showBackground = true, backgroundColor = 0xFF071A16, widthDp = 412)
@Composable
private fun BottomNavHomePreview() {
    PreviewBar("home")
}

@Preview(name = "Bottom nav — Missions", showBackground = true, backgroundColor = 0xFF071A16, widthDp = 412)
@Composable
private fun BottomNavMissionsPreview() {
    PreviewBar("missions")
}

@Preview(name = "Bottom nav — Progress", showBackground = true, backgroundColor = 0xFF071A16, widthDp = 412)
@Composable
private fun BottomNavProgressPreview() {
    PreviewBar("progress")
}

@Preview(name = "Bottom nav — Settings", showBackground = true, backgroundColor = 0xFF071A16, widthDp = 412)
@Composable
private fun BottomNavSettingsPreview() {
    PreviewBar("settings")
}

@Preview(name = "Bottom nav — Badge", showBackground = true, backgroundColor = 0xFF071A16, widthDp = 412)
@Composable
private fun BottomNavBadgePreview() {
    val items = previewItems.mapIndexed { index, item ->
        if (index == 0) {
            item.copy(badgeCount = 2, badgeContentDescription = "2 unread")
        } else {
            item
        }
    }
    PreviewBar(selectedRoute = "home", items = items)
}

@Preview(
    name = "Bottom nav — Narrow, large font",
    showBackground = true,
    backgroundColor = 0xFF071A16,
    widthDp = 320,
    fontScale = 1.3f,
)
@Composable
private fun BottomNavNarrowPreview() {
    PreviewBar("progress")
}

/**
 * The boundary from the other side: a 412 dp phone at 1.3x leaves about 87 dp
 * per slot in the preview environment (layoutlib adds 8 dp horizontal system
 * insets per side; a real portrait phone leaves ~91 dp), so labels stay visible
 * either way. 320 dp at the same scale cannot fit them and collapses to
 * icon-only.
 */
@Preview(
    name = "Bottom nav — Phone, large font",
    showBackground = true,
    backgroundColor = 0xFF071A16,
    widthDp = 412,
    fontScale = 1.3f,
)
@Composable
private fun BottomNavPhoneLargeFontPreview() {
    PreviewBar("progress")
}
