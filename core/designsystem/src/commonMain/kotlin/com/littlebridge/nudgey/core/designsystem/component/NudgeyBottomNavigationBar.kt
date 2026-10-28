/*
 * LOCKED COMPONENT - DO NOT MODIFY WITHOUT EXPLICIT USER PERMISSION.
 *
 * This file defines the approved Nudgey floating bottom navigation contract: geometry, styling,
 * selected bubble, icons, labels, badges, animation, accessibility, and item behavior.
 *
 * Any UI, UX, styling, animation, accessibility, or code-logic change requires explicit user
 * permission. A feature task that merely says "reuse the existing navigation" is not permission.
 * Destinations and route wiring live in NudgeyApp.kt and are locked with this component.
 * The component-local NavColors and sizing values are intentionally part of this approved contract.
 */
package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.GrowthGreen

/** A top-level destination rendered by [NudgeyBottomNavigationBar]. */
data class NudgeyBottomNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val route: String,
    val badgeCount: Int? = null,
    val badgeContentDescription: String? = null,
    val enabled: Boolean = true,
)

private object NavColors {
    val BarTop = Color(0xF20B211A)
    val BarBottom = Color(0xF2071A16)
    val BarBorder = Color(0xFF168653)
    val ActiveIcon = Color(0xFFB8FF65)
    val ActiveLabel = Color(0xFFD7FF72)
    val ActiveBorder = Color(0xFF8FEA45)
    val ActiveFillTop = Color(0xFF174E2C)
    val ActiveFillBottom = Color(0xFF103D25)
    val InactiveIcon = Color(0xFF84948C)
    val InactiveLabel = Color(0xFFA7B4AD)
    val Badge = Color(0xFFFF4055)
    val Glow = Color(0xFFA3F75A)
}

/**
 * Floating, equal-slot bottom navigation. The lime bubble is intentionally
 * measured from the selected slot rather than from label content, so route
 * changes never alter slot widths or bar dimensions.
 */
@Composable
fun NudgeyBottomNavigationBar(
    items: List<NudgeyBottomNavItem>,
    selectedRoute: String?,
    onSelect: (NudgeyBottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
    barHeight: Dp = 76.dp,
    horizontalMargin: Dp = 16.dp,
    verticalMargin: Dp = 8.dp,
    contentHorizontalInset: Dp = 8.dp,
    contentVerticalInset: Dp = 7.dp,
    bubbleHorizontalInset: Dp = 4.dp,
    bubbleVerticalInset: Dp = 2.dp,
) {
    if (items.isEmpty()) return
    val selectedIndex = items.indexOfFirst { it.enabled && it.route == selectedRoute }
    val outerShape = RoundedCornerShape(38.dp)

    Box(
        modifier = modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = horizontalMargin, vertical = verticalMargin),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .shadow(
                    elevation = 18.dp,
                    shape = outerShape,
                    ambientColor = Color.Black.copy(alpha = 0.34f),
                    spotColor = Color.Black.copy(alpha = 0.30f),
                )
                .clip(outerShape)
                .background(
                    Brush.verticalGradient(listOf(NavColors.BarTop, NavColors.BarBottom)),
                )
                .border(1.dp, NavColors.BarBorder.copy(alpha = 0.92f), outerShape),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = contentHorizontalInset, vertical = contentVerticalInset),
            ) {
                val slotWidth = maxWidth / items.size
                val bubbleWidth = (slotWidth - bubbleHorizontalInset * 2).coerceAtLeast(0.dp)
                val bubbleHeight = (maxHeight - bubbleVerticalInset * 2).coerceAtLeast(0.dp)
                val bubbleOffset by animateDpAsState(
                    targetValue = if (selectedIndex >= 0) slotWidth * selectedIndex else 0.dp,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "bottomNavBubbleOffset",
                )

                if (selectedIndex >= 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(x = bubbleOffset + bubbleHorizontalInset)
                            .width(bubbleWidth)
                            .height(bubbleHeight)
                            .shadow(
                                elevation = 10.dp,
                                shape = RoundedCornerShape(30.dp),
                                ambientColor = NavColors.Glow.copy(alpha = 0.18f),
                                spotColor = NavColors.Glow.copy(alpha = 0.30f),
                            )
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(NavColors.ActiveFillTop, NavColors.ActiveFillBottom),
                                ),
                            )
                            .border(
                                width = 1.2.dp,
                                color = NavColors.ActiveBorder.copy(alpha = 0.86f),
                                shape = RoundedCornerShape(30.dp),
                            ),
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .selectableGroup(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEach { item ->
                        val selected = item.enabled && item.route == selectedRoute
                        NavSlot(
                            item = item,
                            selected = selected,
                            onClick = { onSelect(item) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavSlot(
    item: NudgeyBottomNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && item.enabled) 0.94f else 1f,
        animationSpec = tween(durationMillis = 130),
        label = "bottomNavPressScale",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            !item.enabled -> NavColors.InactiveIcon.copy(alpha = 0.38f)
            selected -> NavColors.ActiveIcon
            else -> NavColors.InactiveIcon
        },
        animationSpec = tween(durationMillis = 180),
        label = "bottomNavIconColor",
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            !item.enabled -> NavColors.InactiveLabel.copy(alpha = 0.38f)
            selected -> NavColors.ActiveLabel
            else -> NavColors.InactiveLabel
        },
        animationSpec = tween(durationMillis = 180),
        label = "bottomNavLabelColor",
    )
    val badgeText = item.badgeCount?.takeIf { it > 0 }?.let { count ->
        if (count > 9) "9+" else count.toString()
    }
    val badgeDescription = if (badgeText != null) item.badgeContentDescription else null
    val accessibilityLabel = item.label

    Column(
        modifier = modifier
            .selectable(
                selected = selected,
                enabled = item.enabled,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityLabel
                if (badgeDescription != null) {
                    stateDescription = badgeDescription
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(23.dp),
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 7.dp, y = (-5).dp)
                            .height(15.dp)
                            .widthIn(min = 15.dp)
                            .clip(CircleShape)
                            .background(NavColors.Badge)
                            .border(1.dp, NavColors.BarTop, CircleShape)
                            .padding(horizontal = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
