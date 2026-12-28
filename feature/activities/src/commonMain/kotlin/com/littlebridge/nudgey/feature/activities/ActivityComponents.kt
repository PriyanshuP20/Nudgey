@file:OptIn(ExperimentalLayoutApi::class)

package com.littlebridge.nudgey.feature.activities

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_bright
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_dim
import com.littlebridge.nudgey.feature.activities.resources.ocean_activity_cook_card
import com.littlebridge.nudgey.feature.activities.resources.ocean_activity_journal_card
import com.littlebridge.nudgey.feature.activities.resources.ocean_activity_music_card
import com.littlebridge.nudgey.feature.activities.resources.ocean_activity_read_card
import com.littlebridge.nudgey.feature.activities.resources.ocean_activity_stretch_card
import com.littlebridge.nudgey.feature.activities.resources.ocean_activity_walk_banner
import com.littlebridge.nudgey.feature.activities.resources.ocean_activity_walk_card
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

internal val LocalActivityGlassBackdrop = compositionLocalOf<Backdrop?> { null }

@Composable
internal fun ActivityPage(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val palette = nudgeyTheme().palette
    val glassBackdrop = rememberLayerBackdrop()
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette.backdropGradient))
                .layerBackdrop(glassBackdrop),
        )
        CompositionLocalProvider(LocalActivityGlassBackdrop provides glassBackdrop) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }
}

@Composable
internal fun ActivityCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    container: Color = Color.Unspecified,
    border: Color = Color.Unspecified,
) {
    val palette = nudgeyTheme().palette
    val resolvedTint = if (tint == Color.Unspecified) palette.textHigh else tint
    val resolvedContainer = if (container == Color.Unspecified) palette.glassTintTop else container
    val resolvedBorder = if (border == Color.Unspecified) {
        palette.accent.copy(alpha = 0.28f * 0.8f)
    } else {
        border
    }
    val backdrop = LocalActivityGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = resolvedContainer.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(resolvedContainer)
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .then(surface)
            .clip(CircleShape)
            .border(1.dp, resolvedBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = resolvedTint,
            modifier = Modifier.size(23.dp),
        )
    }
}

@Composable
internal fun ActivityFavoriteButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onImage: Boolean = false,
    contentDescription: String? = null,
) {
    val palette = nudgeyTheme().palette
    val tint = if (selected) palette.accentInk else palette.textHigh
    val description = contentDescription ?: stringResource(
        if (selected) Res.string.activity_favorite_remove else Res.string.activity_favorite_add,
    )
    ActivityCircleButton(
        icon = if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
        contentDescription = description,
        onClick = onClick,
        modifier = modifier,
        tint = tint,
        container = if (onImage) palette.glassOverlaySolid.copy(alpha = 0.60f) else palette.glassTintTop,
        border = if (selected) palette.accent.copy(alpha = 0.7f) else palette.accent.copy(alpha = 0.28f * 0.8f),
    )
}

@Composable
internal fun ActivityTopBar(
    onBack: () -> Unit,
    title: String? = null,
    favoriteSelected: Boolean? = null,
    onFavoriteClick: (() -> Unit)? = null,
    favoriteContentDescription: String? = null,
    onShareClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.XLarge),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
    ) {
        ActivityCircleButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(Res.string.activity_back),
            onClick = onBack,
        )
        if (title != null) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textHigh,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        if (onFavoriteClick != null && favoriteSelected != null) {
            ActivityFavoriteButton(
                selected = favoriteSelected,
                onClick = onFavoriteClick,
                contentDescription = favoriteContentDescription,
            )
        }
        if (onShareClick != null) {
            ActivityCircleButton(
                icon = Icons.Outlined.Share,
                contentDescription = stringResource(Res.string.activity_share),
                onClick = onShareClick,
            )
        }
    }
}

@Composable
internal fun ActivitySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onFilterClick: (() -> Unit)? = null,
    filterExpanded: Boolean = false,
    filterActive: Boolean = false,
) {
    val palette = nudgeyTheme().palette
    // The placeholder is only a visual sibling; the field itself needs a
    // persistent name for TalkBack. There is no separate hint string, so the
    // placeholder copy doubles as the accessible name.
    val searchDescription = stringResource(Res.string.activity_search_placeholder)
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = NudgeyRadius.PillShape
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
            shadowRadius = 10.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.92f))
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .then(surface)
            .clip(shape)
            .border(1.dp, palette.accent.copy(alpha = 0.28f * 0.65f), shape)
            .padding(start = NudgeySpacing.XLarge, end = NudgeySpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = palette.textMid,
            modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(Res.string.activity_search_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textLow,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = searchDescription },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textHigh),
                singleLine = true,
                cursorBrush = SolidColor(palette.accent),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.activity_search_clear),
                    tint = palette.textMid,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (onFilterClick != null) {
            IconButton(
                onClick = onFilterClick,
                modifier = Modifier.semantics { selected = filterActive },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = stringResource(Res.string.activity_filter),
                    tint = if (filterExpanded || filterActive) palette.accentInk else palette.textMid,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
internal fun ActivityCategoryRail(
    selected: ActivityCategory?,
    onSelect: (ActivityCategory?) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CategoryTile(
            label = stringResource(Res.string.activity_category_all),
            icon = Icons.Outlined.GridView,
            selected = selected == null,
            compact = compact,
            onClick = { onSelect(null) },
        )
        ActivityCategory.entries.forEach { category ->
            CategoryTile(
                label = stringResource(category.label),
                icon = category.icon,
                selected = selected == category,
                compact = compact,
                onClick = { onSelect(category) },
            )
        }
    }
}

@Composable
private fun CategoryTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val container by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.glassTintTop.copy(alpha = 0.9f),
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "categoryFill",
    )
    val content by animateColorAsState(
        targetValue = if (selected) palette.onAccent else palette.textMid,
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "categoryContent",
    )
    val width = if (compact) 74.dp else 82.dp
    val height = if (compact) 78.dp else 92.dp
    val shape = RoundedCornerShape(if (compact) NudgeyRadius.Large else NudgeyRadius.XLarge)
    Column(
        modifier = Modifier
            .width(width)
            .height(height)
            .then(
                if (!selected) {
                    Modifier.nudgeyStaticGlass(
                        shape = shape,
                        tintTop = palette.glassTintTop.copy(alpha = 0.55f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.45f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.glassBorderTop.copy(alpha = 0.14f),
                                palette.accent.copy(alpha = 0.28f * 0.60f),
                            ),
                        ),
                        shadowRadius = 8.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(if (selected) container else Color.Transparent)
            .border(
                1.dp,
                if (selected) palette.accent else palette.accent.copy(alpha = 0.28f * 0.6f),
                shape,
            )
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(vertical = if (compact) 9.dp else 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(if (compact) 22.dp else 26.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = content,
            maxLines = 1,
        )
    }
}

@Composable
internal fun ActivityPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    opaque: Boolean = false,
    prominent: Boolean = false,
) {
    val palette = nudgeyTheme().palette
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = NudgeyRadius.PillShape
    val surface = if (opaque) {
        Modifier
            .clip(shape)
            .background(palette.screenOverlayBottom.copy(alpha = 0.96f))
    } else if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.34f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.40f),
            shadowRadius = 6.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassOverlaySolid.copy(alpha = 0.80f))
    }
    Row(
        modifier = modifier
            .then(surface)
            .clip(shape)
            .border(
                width = 1.dp,
                color = palette.accent.copy(alpha = if (opaque) 0.42f else 0.28f * 0.55f),
                shape = shape,
            )
            .padding(
                horizontal = if (prominent) 14.dp else 11.dp,
                vertical = if (prominent) 8.dp else 6.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.textHigh,
                modifier = Modifier.size(if (prominent) 16.dp else 14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (prominent) 12.sp else 11.sp,
            ),
            color = palette.textHigh,
            // Badges sit in fixed-width cards; allow a second line so large
            // font scales wrap instead of clipping inside the pill.
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal enum class OceanActivityArtRole { BANNER, CARD }

/**
 * Finished Ocean activity artwork supplied in the theme pack. The crops carry
 * a baked English duration chip; screens cover it with an opaque, localized
 * [ActivityPill] at the same top-end position. The baked activity icon is
 * language-neutral and stays. Forest keeps its bundled art and native chrome.
 */
@Composable
internal fun oceanActivityArt(id: String, role: OceanActivityArtRole): DrawableResource? {
    if (!nudgeyTheme().id.isOcean) return null
    return when (id) {
        "go-for-a-walk" -> if (role == OceanActivityArtRole.BANNER) {
            ActivitiesRes.drawable.ocean_activity_walk_banner
        } else {
            ActivitiesRes.drawable.ocean_activity_walk_card
        }
        "listen-to-music" -> ActivitiesRes.drawable.ocean_activity_music_card
        "stretch" -> ActivitiesRes.drawable.ocean_activity_stretch_card
        "journal" -> ActivitiesRes.drawable.ocean_activity_journal_card
        "read-a-book" -> ActivitiesRes.drawable.ocean_activity_read_card
        "cook-something-simple" -> ActivitiesRes.drawable.ocean_activity_cook_card
        else -> null
    }
}

@Composable
internal fun ActivityImage(
    resource: DrawableResource,
    modifier: Modifier = Modifier,
    overlay: Boolean = true,
    slot: ThemeAssetSlot = ThemeAssetSlot.ACTIVITY_FOREST,
    oceanArt: DrawableResource? = null,
) {
    val palette = nudgeyTheme().palette
    Box(modifier = modifier) {
        Image(
            painter = if (oceanArt != null) painterResource(oceanArt) else themePainter(slot, resource),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (overlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.45f to palette.glassTintTop.copy(alpha = 0.18f),
                            1f to palette.glassTintBottom.copy(alpha = 0.96f),
                        ),
                    ),
            )
        }
    }
}

@Composable
internal fun ActivitySectionHeader(
    title: String,
    onSeeAll: (() -> Unit)? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                ),
                color = palette.textHigh,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
            }
        }
        if (onSeeAll != null) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(NudgeyRadius.PillShape)
                    .clickable(onClick = onSeeAll)
                    .padding(start = NudgeySpacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.activity_see_all),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentInk,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
internal fun FeaturedActivityCard(
    activity: ResolvedActivity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    energyLabel: String? = null,
    tried: Boolean = false,
    artModifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.XLarge),
                tintTop = palette.glassTintTop.copy(alpha = 0.86f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.92f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop,
                        palette.accent.copy(alpha = 0.28f * 0.70f),
                    ),
                ),
                shadowRadius = 14.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clickable(onClick = onClick),
    ) {
        val oceanArt = oceanActivityArt(activity.id, OceanActivityArtRole.BANNER)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (oceanArt != null) {
                        Modifier.aspectRatio(2.81f)
                    } else {
                        Modifier.height(194.dp)
                    },
                ),
        ) {
            if (theme.id.isFire) {
                // Fire's featured card uses the living (but static) Emberlands
                // world instead of the generic flame art. The same glass fade
                // and content pills sit on top, so the card's logic, tags and
                // reading order stay untouched.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(artModifier)
                        .testTag("emberlands_featured_activity_scene"),
                ) {
                    EmberlandsScene(
                        variant = EmberlandsSceneVariant.ACTIVITIES,
                        modifier = Modifier.fillMaxSize(),
                        animate = false,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.45f to palette.glassTintTop.copy(alpha = 0.18f),
                                    1f to palette.glassTintBottom.copy(alpha = 0.96f),
                                ),
                            ),
                    )
                }
            } else {
                ActivityImage(
                    resource = activity.image,
                    slot = activity.artSlot,
                    oceanArt = oceanArt,
                    overlay = oceanArt == null,
                    modifier = Modifier.fillMaxSize().then(artModifier),
                )
            }
            FlowRow(
                modifier = Modifier.align(Alignment.TopEnd).padding(NudgeySpacing.Medium),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (energyLabel != null) {
                    val energyDescription = stringResource(Res.string.activity_details_energy) + ": " + energyLabel
                    ActivityPill(
                        text = energyLabel,
                        icon = Icons.Outlined.Bolt,
                        opaque = oceanArt != null,
                        prominent = oceanArt != null,
                        modifier = Modifier.clearAndSetSemantics {
                            contentDescription = energyDescription
                        },
                    )
                }
                ActivityPill(
                    text = activity.durationLabel,
                    icon = Icons.Outlined.Schedule,
                    opaque = oceanArt != null,
                    prominent = oceanArt != null,
                )
            }
            if (oceanArt == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(NudgeySpacing.Large)
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = activity.activityIcon,
                        contentDescription = null,
                        tint = palette.onAccent,
                        modifier = Modifier.size(25.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(start = NudgeySpacing.Large, top = 10.dp, end = NudgeySpacing.Medium, bottom = NudgeySpacing.Large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
                Text(
                    text = activity.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMid,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (tried) {
                    Spacer(modifier = Modifier.height(6.dp))
                    ActivityPill(
                        text = stringResource(Res.string.activity_tried),
                        icon = Icons.Filled.Check,
                    )
                }
            }
            // Visual affordance only: the card is already one click target, so
            // a second tappable node would duplicate the action and its label.
            Box(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(palette.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
internal fun QuickPickCard(
    activity: ResolvedActivity,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
    energyLabel: String? = null,
    tried: Boolean = false,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    Column(
        modifier = modifier
            .width(156.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.Large),
                tintTop = palette.glassTintTop.copy(alpha = 0.82f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.88f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.20f),
                        palette.accent.copy(alpha = 0.28f * 0.60f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clickable(onClick = onClick),
    ) {
        val oceanArt = oceanActivityArt(activity.id, OceanActivityArtRole.CARD)
        Box(modifier = Modifier.fillMaxWidth().height(if (oceanArt != null) 104.dp else 125.dp)) {
            if (theme.id.isFire) {
                // Small static Emberlands plate keeps quick picks in the same
                // world as the featured card without adding motion per card.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("emberlands_quick_pick_scene_${activity.id}"),
                ) {
                    EmberlandsScene(
                        variant = EmberlandsSceneVariant.ACTIVITIES,
                        modifier = Modifier.fillMaxSize(),
                        animate = false,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.45f to palette.glassTintTop.copy(alpha = 0.18f),
                                    1f to palette.glassTintBottom.copy(alpha = 0.96f),
                                ),
                            ),
                    )
                }
            } else {
                ActivityImage(
                    resource = activity.image,
                    slot = activity.artSlot,
                    oceanArt = oceanArt,
                    overlay = oceanArt == null,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (oceanArt != null) {
                // Keep the favourite action clear of the body copy so titles and
                // descriptions get the full card width.
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(NudgeySpacing.XSmall)
                        .size(48.dp)
                        .testTag("activity_favorite")
                        .clickable(role = Role.Button, onClick = onFavoriteClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.glassTintTop.copy(alpha = 0.72f))
                            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.30f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(
                                if (favorite) Res.string.activity_favorite_remove else Res.string.activity_favorite_add,
                            ),
                            tint = if (favorite) palette.accentInk else palette.textHigh,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.TopEnd).padding(NudgeySpacing.Small),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ActivityPill(
                        text = activity.durationLabel,
                        icon = Icons.Outlined.Schedule,
                        opaque = true,
                    )
                    if (energyLabel != null) {
                        val energyDescription = stringResource(Res.string.activity_details_energy) + ": " + energyLabel
                        ActivityPill(
                            text = energyLabel,
                            icon = Icons.Outlined.Bolt,
                            opaque = true,
                            modifier = Modifier.clearAndSetSemantics {
                                contentDescription = energyDescription
                            },
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.align(Alignment.TopEnd).padding(NudgeySpacing.Small),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ActivityPill(
                        text = activity.durationLabel,
                        icon = Icons.Outlined.Schedule,
                    )
                    if (energyLabel != null) {
                        val energyDescription = stringResource(Res.string.activity_details_energy) + ": " + energyLabel
                        ActivityPill(
                            text = energyLabel,
                            icon = Icons.Outlined.Bolt,
                            modifier = Modifier.clearAndSetSemantics {
                                contentDescription = energyDescription
                            },
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(9.dp)
                        .size(35.dp)
                        .clip(CircleShape)
                        .background(palette.glassTintTop.copy(alpha = 0.9f))
                        .border(1.dp, palette.accent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = activity.activityIcon,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(start = 11.dp, top = 9.dp, end = 7.dp, bottom = NudgeySpacing.Medium),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.textHigh,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
                    Text(
                        text = activity.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMid,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (oceanArt == null) {
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("activity_favorite"),
                    ) {
                        Icon(
                            imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(
                                if (favorite) Res.string.activity_favorite_remove else Res.string.activity_favorite_add,
                            ),
                            tint = if (favorite) palette.accentInk else palette.textHigh,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            // The tried badge gets the full card width so it does not wrap
            // per-character next to the 48dp favourite target at large fonts.
            if (tried) {
                Spacer(modifier = Modifier.height(4.dp))
                ActivityPill(
                    text = stringResource(Res.string.activity_tried),
                    icon = Icons.Filled.Check,
                )
            }
        }
    }
}

@Composable
internal fun GridActivityCard(
    activity: ResolvedActivity,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
    artModifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 268.dp)
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .background(palette.glassTintTop)
            .border(1.dp, palette.accent.copy(alpha = 0.28f * 0.6f), RoundedCornerShape(NudgeyRadius.Large))
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
            ActivityImage(
                resource = activity.image,
                slot = activity.artSlot,
                modifier = Modifier.fillMaxSize().then(artModifier),
            )
            ActivityPill(
                text = activity.durationLabel,
                icon = Icons.Outlined.Schedule,
                modifier = Modifier.align(Alignment.TopEnd).padding(NudgeySpacing.Small),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(9.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.glassTintTop.copy(alpha = 0.92f))
                    .border(1.dp, palette.accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = activity.activityIcon,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(start = 11.dp, top = NudgeySpacing.Small, end = NudgeySpacing.Small, bottom = NudgeySpacing.Medium)) {
            Text(
                text = activity.categoryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textLow,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = activity.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textHigh,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("activity_favorite"),
                ) {
                    Icon(
                        imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (favorite) Res.string.activity_favorite_remove else Res.string.activity_favorite_add,
                        ),
                        tint = if (favorite) palette.accentInk else palette.textMid,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
            Text(
                text = activity.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun ActivityPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(NudgeyRadius.PillShape)
            .background(if (enabled) palette.accent else palette.accent.copy(alpha = 0.28f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = NudgeySpacing.XXLarge, vertical = NudgeySpacing.Large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.onAccent,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
            color = palette.onAccent,
        )
    }
}

@Composable
internal fun ActivityEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    // Wave 2 state grammar: zero-results/not-found is a dormant seed (dim
    // sapling); errors keep the bright sapling. Art only — copy/actions same.
    dormant: Boolean = false,
) {
    NudgeyEmptyState(
        title = title,
        body = body,
        slot = if (dormant) ThemeAssetSlot.ACTIVITY_SAPLING_DIM else ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT,
        fallbackArt = if (dormant) ActivitiesRes.drawable.activity_sapling_dim else ActivitiesRes.drawable.activity_sapling_bright,
        actionLabel = actionLabel,
        onAction = onAction,
        modifier = modifier,
    )
}
