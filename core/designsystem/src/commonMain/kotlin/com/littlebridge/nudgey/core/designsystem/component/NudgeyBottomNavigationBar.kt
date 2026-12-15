/*
 * LOCKED COMPONENT - DO NOT MODIFY WITHOUT EXPLICIT USER PERMISSION.
 *
 * This file defines the approved Nudgey floating bottom navigation contract: geometry, styling,
 * selected bubble, icons, labels, badges, animation, accessibility, and item behavior.
 *
 * Any UI, UX, styling, animation, accessibility, or code-logic change requires explicit user
 * permission. A feature task that merely says "reuse the existing navigation" is not permission.
 * Destinations and route wiring live in NudgeyApp.kt and are locked with this component.
 * The component-local palette tokens (via `nudgeyTheme().palette.nav`) and sizing values are intentionally part of this approved contract.
 */
package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import com.kashif_e.backdrop.effects.colorControls
import com.kashif_e.backdrop.effects.lens
import com.kashif_e.backdrop.effects.vibrancy
import com.kashif_e.backdrop.highlight.Highlight
import com.kashif_e.backdrop.shadow.InnerShadow
import com.kashif_e.backdrop.shadow.Shadow
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.nudgeySpring
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme

/** A top-level destination rendered by [NudgeyBottomNavigationBar]. */
data class NudgeyBottomNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val route: String,
    val badgeCount: Int? = null,
    val badgeContentDescription: String? = null,
    /**
     * Non-numeric leaf badge (a leaf glyph in the badge dot) for destinations
     * with earned growth to show, e.g. Progress after a completed session.
     * Precedence: a positive [badgeCount] wins — when both are set the count
     * renders and the leaf is suppressed.
     */
    val badgeLeaf: Boolean = false,
    val enabled: Boolean = true,
)

/**
 * Geometry-only accommodation for scaled text: the approved 76 dp bar keeps its
 * baseline at 1x and grows so two-line labels fit. The cap keeps extreme system
 * scales from consuming the screen.
 */
internal fun bottomNavBarHeight(fontScale: Float, baseHeight: Dp = 76.dp): Dp {
    val scale = fontScale.coerceIn(1f, 3f)
    return baseHeight + ((scale - 1f) * 40f).dp
}

/** Font scale above which the bar is icon-only by product decision (see docs/APP_IMPROVEMENTS_100.md). */
internal const val NAV_LABELS_MAX_FONT_SCALE = 1.5f

/**
 * Minimum slot width that fits the widest destination label on one line at
 * [fontScale]. Inter Medium/Semibold advances at the shipped 12 sp label style
 * peak near 53 dp for "Progress"/"Progreso" (es); the extra 8 dp is breathing
 * room. The budget follows the user's font scale and shares
 * [bottomNavBarHeight]'s 3x cap.
 */
internal fun minimumLabelSlotWidth(fontScale: Float): Dp =
    (53.dp * fontScale.coerceIn(0.85f, 3f)) + 8.dp

/**
 * Whether a slot can show a label. Slots collapse to an icon-only target when
 * the scaled label would not fit the slot, or when the user's font scale passes
 * [NAV_LABELS_MAX_FONT_SCALE]; the label stays available to accessibility
 * services through the slot's content description.
 *
 * Reversal note: an earlier revision always drew labels and only grew the bar,
 * which collided at 320 dp/1.3x. Approved by the user on 2026-11-30.
 */
internal fun bottomNavLabelFits(slotWidth: Dp, fontScale: Float): Boolean =
    fontScale <= NAV_LABELS_MAX_FONT_SCALE && slotWidth >= minimumLabelSlotWidth(fontScale)

/**
 * Floating, equal-slot bottom navigation. The lime bubble is intentionally
 * measured from the selected slot rather than from label content, so route
 * changes never alter slot widths or bar dimensions.
 */
@Composable
fun NudgeyBottomNavigationBar(
    items: List<NudgeyBottomNavItem>,
    selectedRoute: String?,
    backdrop: Backdrop,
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
    val nav = nudgeyTheme().palette.nav
    val fontScale = LocalDensity.current.fontScale
    val selectedIndex = items.indexOfFirst { it.enabled && it.route == selectedRoute }
    val outerShape = RoundedCornerShape(38.dp)
    // Two live backdrop samples and the animated sheen run every frame. Swap
    // them for flat, opaque equivalents when the host is scrolling or the
    // device is low on RAM; the resting, full-quality look is unchanged.
    val lowRam = LocalNudgeyLowRam.current
    val flatGlass = LocalGlassSimplified.current || lowRam

    BoxWithConstraints(
        modifier = modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = horizontalMargin, vertical = verticalMargin),
    ) {
        // maxWidth here already excludes horizontalMargin. Subtract the content
        // inset to get the width the slots actually divide up, then let the
        // label decision drive the height so an icon-only bar does not keep the
        // two-line-label budget.
        val slotWidth = ((maxWidth - contentHorizontalInset * 2) / items.size).coerceAtLeast(0.dp)
        val showLabels = bottomNavLabelFits(slotWidth, fontScale)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bottomNavBarHeight(if (showLabels) fontScale else 1f, barHeight))
                .then(
                    if (flatGlass) {
                        Modifier.background(
                            Brush.verticalGradient(
                                listOf(
                                    nav.barTop.copy(alpha = 0.36f),
                                    nav.barMid.copy(alpha = 0.42f),
                                    nav.barBottom.copy(alpha = 0.48f),
                                ),
                            ),
                        )
                    } else {
                        Modifier.drawBackdrop(
                            backdrop = backdrop,
                            shape = { outerShape },
                            effects = {
                                vibrancy()
                                colorControls(
                                    brightness = -0.04f,
                                    contrast = 1.08f,
                                    saturation = 1.14f,
                                )
                                blur(radius = 8.dp.toPx())
                                lens(
                                    refractionHeight = 40.dp.toPx(),
                                    refractionAmount = 54.dp.toPx(),
                                    depthEffect = true,
                                    chromaticAberration = true,
                                )
                            },
                            highlight = {
                                Highlight.Ambient.copy(
                                    width = 2.5.dp,
                                    blurRadius = 2.5.dp,
                                    alpha = 1f,
                                )
                            },
                            shadow = {
                                Shadow(
                                    radius = 18.dp,
                                    offset = DpOffset.Zero,
                                    color = Color.Black.copy(alpha = 0.34f),
                                )
                            },
                            innerShadow = {
                                InnerShadow(
                                    radius = 18.dp,
                                    color = Color.Black.copy(alpha = 0.20f),
                                )
                            },
                            onDrawSurface = {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            nav.barTop.copy(alpha = 0.24f),
                                            nav.barMid.copy(alpha = 0.30f),
                                            nav.barBottom.copy(alpha = 0.36f),
                                        ),
                                    ),
                                )
                            },
                        )
                    },
                )
                .clip(outerShape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            nav.borderTop,
                            nav.borderBottom,
                            nav.borderTop.copy(alpha = 0.55f),
                        ),
                    ),
                    shape = outerShape,
                )
                .border(0.5.dp, nav.glassHighlight.copy(alpha = 0.22f), outerShape),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                nav.glassHighlight.copy(alpha = 0.58f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                nav.glow.copy(alpha = 0.18f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            LiquidGlassSheen(modifier = Modifier.matchParentSize())
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = contentHorizontalInset, vertical = contentVerticalInset),
            ) {
                val bubbleWidth = (slotWidth - bubbleHorizontalInset * 2).coerceAtLeast(0.dp)
                val bubbleHeight = (maxHeight - bubbleVerticalInset * 2).coerceAtLeast(0.dp)
                val bubbleOffset by animateDpAsState(
                    targetValue = if (selectedIndex >= 0) slotWidth * selectedIndex else 0.dp,
                    animationSpec = nudgeySpring<Dp>(),
                    label = "bottomNavBubbleOffset",
                )

                if (selectedIndex >= 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(x = bubbleOffset + bubbleHorizontalInset)
                            .width(bubbleWidth)
                            .height(bubbleHeight)
                            .then(
                                if (lowRam) {
                                    Modifier
                                } else {
                                    Modifier.blur(
                                        radius = 10.dp,
                                        edgeTreatment = BlurredEdgeTreatment.Unbounded,
                                    )
                                },
                            )
                            .background(
                                nav.glow.copy(alpha = 0.14f),
                                RoundedCornerShape(30.dp),
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(x = bubbleOffset + bubbleHorizontalInset)
                            .width(bubbleWidth)
                            .height(bubbleHeight)
                            .then(
                                if (flatGlass) {
                                    Modifier.background(
                                        Brush.verticalGradient(
                                            listOf(
                                                nav.activeFillTop.copy(alpha = 0.88f),
                                                nav.activeFillBottom.copy(alpha = 0.94f),
                                            ),
                                        ),
                                        RoundedCornerShape(30.dp),
                                    )
                                } else {
                                    Modifier.drawBackdrop(
                                        backdrop = backdrop,
                                        shape = { RoundedCornerShape(30.dp) },
                                        effects = {
                                            vibrancy()
                                            colorControls(
                                                brightness = -0.04f,
                                                contrast = 1.08f,
                                                saturation = 1.22f,
                                            )
                                            blur(radius = 6.dp.toPx())
                                            lens(
                                                refractionHeight = 18.dp.toPx(),
                                                refractionAmount = 24.dp.toPx(),
                                                depthEffect = true,
                                                chromaticAberration = true,
                                            )
                                        },
                                        highlight = {
                                            Highlight.Ambient.copy(
                                                width = 1.5.dp,
                                                blurRadius = 1.5.dp,
                                                alpha = 1f,
                                            )
                                        },
                                        shadow = {
                                            Shadow(
                                                radius = 12.dp,
                                                color = nav.glow.copy(alpha = 0.32f),
                                            )
                                        },
                                        innerShadow = {
                                            InnerShadow(
                                                radius = 10.dp,
                                                color = Color.Black.copy(alpha = 0.26f),
                                            )
                                        },
                                        onDrawSurface = {
                                            drawRect(
                                                brush = Brush.verticalGradient(
                                                    listOf(
                                                        nav.activeFillTop.copy(alpha = 0.34f),
                                                        nav.activeFillBottom.copy(alpha = 0.44f),
                                                    ),
                                                ),
                                            )
                                            drawRect(nav.glow.copy(alpha = 0.08f))
                                        },
                                    )
                                },
                            )
                            .clip(RoundedCornerShape(30.dp))
                            .border(
                                width = 1.2.dp,
                                brush = Brush.verticalGradient(
                                    listOf(nav.activeBorder, nav.borderTop),
                                ),
                                shape = RoundedCornerShape(30.dp),
                            )
                            .border(
                                0.5.dp,
                                nav.glassHighlight.copy(alpha = 0.30f),
                                RoundedCornerShape(30.dp),
                            ),
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .selectableGroup()
                        .focusGroup(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEach { item ->
                        val selected = item.enabled && item.route == selectedRoute
                        NavSlot(
                            item = item,
                            selected = selected,
                            showLabel = showLabels,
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
private fun LiquidGlassSheen(modifier: Modifier = Modifier) {
    val nav = nudgeyTheme().palette.nav
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    if (lowRam) return
    val animate = !reduceMotion && !lowRam
    val transition = rememberInfiniteTransition(label = "bottomNavLiquidGlass")
    val animatedPhase = if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = NudgeyMotion.Ambient.NavSheen, easing = NudgeyMotion.Linear),
                repeatMode = RepeatMode.Restart,
            ),
            label = "bottomNavSheenPhase",
        )
    } else {
        null
    }
    val phase = animatedPhase?.value ?: 1f
    Canvas(modifier = modifier) {
        // A glint along the rim, not a full-height orb: a large tinted blob
        // read as a second selected tab when it passed a destination.
        val radius = size.height * 0.85f
        val travel = size.width + radius * 2f
        val head = -radius + phase * travel
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    nav.glassHighlight.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(head, size.height * 0.16f),
                radius = radius,
            ),
            radius = radius,
            center = Offset(head, size.height * 0.16f),
        )
        val tail = size.width + radius - phase * travel
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    nav.glassTint.copy(alpha = 0.045f),
                    Color.Transparent,
                ),
                center = Offset(tail, size.height * 0.86f),
                radius = radius * 0.6f,
            ),
            radius = radius * 0.6f,
            center = Offset(tail, size.height * 0.86f),
        )
    }
}

@Composable
private fun NavSlot(
    item: NudgeyBottomNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = rememberNudgeyHaptics()
    val nav = nudgeyTheme().palette.nav
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && item.enabled) 0.97f else 1f,
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "bottomNavPressScale",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            !item.enabled -> nav.inactiveIcon.copy(alpha = 0.38f)
            selected -> nav.activeIcon
            else -> nav.inactiveIcon
        },
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "bottomNavIconColor",
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            !item.enabled -> nav.inactiveLabel.copy(alpha = 0.38f)
            selected -> nav.activeLabel
            else -> nav.inactiveLabel
        },
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "bottomNavLabelColor",
    )
    val badgeText = item.badgeCount?.takeIf { it > 0 }?.let { count ->
        if (count > 9) "9+" else count.toString()
    }
    // A numeric badge wins over the leaf when both are set (see badgeLeaf).
    val showLeafBadge = item.badgeLeaf && badgeText == null
    val badgeDescription = if (badgeText != null || showLeafBadge) {
        item.badgeContentDescription
    } else {
        null
    }
    val accessibilityLabel = item.label

    Column(
        modifier = modifier
            .testTag("nav_${item.id}")
            .nudgeyFocusRing(RoundedCornerShape(NudgeyRadius.Large))
            .selectable(
                selected = selected,
                enabled = item.enabled,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.perform(NudgeyHaptic.NAVIGATION)
                    onClick()
                },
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
                            .background(nav.badge)
                            .border(1.dp, nav.barTop, CircleShape)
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
                            color = Color.White, // theme-allow: badge text on the solid coral badge
                            maxLines = 1,
                        )
                    }
                } else if (showLeafBadge) {
                    // Same dot chrome as the numeric badge, leaf glyph instead
                    // of a count. Meaning rides on the slot's merged semantics
                    // (badgeContentDescription), not on this decorative icon.
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 7.dp, y = (-5).dp)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(nav.badge)
                            .border(1.dp, nav.barTop, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Eco,
                            contentDescription = null,
                            tint = Color.White, // theme-allow: leaf glyph on the solid coral badge
                            modifier = Modifier.size(9.dp),
                        )
                    }
                }
            }
            if (showLabel) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = labelColor,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
