package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/**
 * Rail labels wrap to two lines, so item targets grow with text scale. The cap
 * keeps extreme system scales from pushing destinations off screen.
 */
internal fun navigationRailItemHeight(fontScale: Float, baseHeight: Dp = 64.dp): Dp {
    val scale = fontScale.coerceIn(1f, 3f)
    return baseHeight + ((scale - 1f) * 32f).dp
}

/**
 * Wide-screen navigation rail. The bottom bar remains the phone pattern; this
 * rail gives tablets and landscape windows a persistent, non-overlapping
 * navigation surface with 64 dp item targets.
 */
@Composable
fun NudgeyNavigationRail(
    items: List<NudgeyBottomNavItem>,
    selectedRoute: String?,
    onSelect: (NudgeyBottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    val nav = palette.nav
    val fontScale = LocalDensity.current.fontScale
    Box(
        modifier = modifier
            .width(112.dp)
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(palette.glassTintTop.copy(alpha = 0.94f)),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(1.dp)
                .fillMaxHeight()
                .background(palette.glassBorderTop.copy(alpha = 0.16f)),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = NudgeySpacing.XLarge, horizontal = NudgeySpacing.Small)
                .selectableGroup()
                        .focusGroup(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            items.forEach { item ->
                val selected = item.enabled && item.route == selectedRoute
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(navigationRailItemHeight(fontScale))
                        .clip(RoundedCornerShape(NudgeyRadius.Large))
                        .background(
                            if (selected) {
                                palette.accent.copy(alpha = 0.16f)
                            } else {
                                Color.Transparent
                            },
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) {
                                palette.accent.copy(alpha = 0.42f)
                            } else {
                                Color.Transparent
                            },
                            shape = RoundedCornerShape(NudgeyRadius.Large),
                        )
                        .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Large))
                        .selectable(
                            selected = selected,
                            enabled = item.enabled,
                            role = Role.Tab,
                            onClick = {
                                haptics.perform(NudgeyHaptic.NAVIGATION)
                                onSelect(item)
                            },
                        )
                        .testTag("rail_${item.id}")
                        .semantics(mergeDescendants = true) {
                            contentDescription = item.label
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = when {
                            !item.enabled -> nav.inactiveIcon.copy(alpha = 0.38f)
                            selected -> nav.activeIcon
                            else -> nav.inactiveIcon
                        },
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = when {
                            !item.enabled -> nav.inactiveLabel.copy(alpha = 0.38f)
                            selected -> nav.activeLabel
                            else -> nav.inactiveLabel
                        },
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
