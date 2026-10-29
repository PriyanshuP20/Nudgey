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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ArrowBack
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal object ActivityColors {
    val Background = Color(0xFF03130F)
    val Surface = Color(0xFF071D16)
    val SurfaceElevated = Color(0xFF0B291E)
    val Border = Color(0xFF126B43)
    val Lime = Color(0xFFA3F75A)
    val LimeBright = Color(0xFFC5FF70)
    val Text = Color(0xFFF4F8F4)
    val TextMuted = Color(0xFFB8C7BD)
    val TextFaint = Color(0xFF84978C)
    val Error = Color(0xFFFF6B75)
}

internal val LocalActivityGlassBackdrop = compositionLocalOf<Backdrop?> { null }

@Composable
internal fun ActivityPage(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val glassBackdrop = rememberLayerBackdrop()
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(ActivityColors.Background, Color(0xFF061A14), ActivityColors.Background),
                    ),
                )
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
    tint: Color = ActivityColors.Text,
    container: Color = Color(0xD90A211A),
    border: Color = ActivityColors.Border.copy(alpha = 0.8f),
) {
    val backdrop = LocalActivityGlassBackdrop.current
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = container.copy(alpha = 0.30f),
            tintBottom = ActivityColors.Background.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(container)
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .then(surface)
            .clip(CircleShape)
            .border(1.dp, border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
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
    val tint = if (selected) ActivityColors.Lime else ActivityColors.Text
    val description = contentDescription ?: stringResource(
        if (selected) Res.string.activity_favorite_remove else Res.string.activity_favorite_add,
    )
    ActivityCircleButton(
        icon = if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
        contentDescription = description,
        onClick = onClick,
        modifier = modifier,
        tint = tint,
        container = if (onImage) Color(0x99071310) else Color(0xD90A211A),
        border = if (selected) ActivityColors.Lime.copy(alpha = 0.7f) else ActivityColors.Border.copy(alpha = 0.8f),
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ActivityCircleButton(
            icon = Icons.Outlined.ArrowBack,
            contentDescription = stringResource(Res.string.activity_back),
            onClick = onBack,
        )
        if (title != null) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = ActivityColors.Text,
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
) {
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = RoundedCornerShape(50)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = ActivityColors.Surface.copy(alpha = 0.30f),
            tintBottom = ActivityColors.Background.copy(alpha = 0.38f),
            shadowRadius = 10.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(ActivityColors.Surface.copy(alpha = 0.92f))
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .then(surface)
            .clip(shape)
            .border(1.dp, ActivityColors.Border.copy(alpha = 0.65f), shape)
            .padding(start = 18.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = ActivityColors.TextMuted,
            modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(Res.string.activity_search_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = ActivityColors.TextFaint,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = ActivityColors.Text),
                singleLine = true,
                cursorBrush = SolidColor(ActivityColors.Lime),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.activity_search_clear),
                    tint = ActivityColors.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (onFilterClick != null) {
            IconButton(onClick = onFilterClick) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = stringResource(Res.string.activity_filter),
                    tint = ActivityColors.TextMuted,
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
    val container by animateColorAsState(
        targetValue = if (selected) ActivityColors.Lime else ActivityColors.Surface.copy(alpha = 0.9f),
        animationSpec = tween(180),
        label = "categoryFill",
    )
    val content by animateColorAsState(
        targetValue = if (selected) ActivityColors.Background else ActivityColors.TextMuted,
        animationSpec = tween(180),
        label = "categoryContent",
    )
    val width = if (compact) 74.dp else 82.dp
    val height = if (compact) 78.dp else 92.dp
    val shape = RoundedCornerShape(if (compact) 20.dp else 24.dp)
    Column(
        modifier = Modifier
            .width(width)
            .height(height)
            .then(
                if (!selected) {
                    Modifier.nudgeyStaticGlass(
                        shape = shape,
                        tintTop = ActivityColors.Surface.copy(alpha = 0.55f),
                        tintBottom = ActivityColors.Background.copy(alpha = 0.45f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.14f),
                                ActivityColors.Border.copy(alpha = 0.60f),
                            ),
                        ),
                        shadowRadius = 8.dp,
                        sheenAlpha = 0.06f,
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(if (selected) container else Color.Transparent)
            .border(
                1.dp,
                if (selected) ActivityColors.Lime else ActivityColors.Border.copy(alpha = 0.6f),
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
) {
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = RoundedCornerShape(50)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = ActivityColors.Surface.copy(alpha = 0.34f),
            tintBottom = ActivityColors.Background.copy(alpha = 0.40f),
            shadowRadius = 6.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(Color(0xCC07130F))
    }
    Row(
        modifier = modifier
            .then(surface)
            .clip(shape)
            .border(1.dp, ActivityColors.Border.copy(alpha = 0.55f), shape)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ActivityColors.Text,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = ActivityColors.Text,
            maxLines = 1,
        )
    }
}

@Composable
internal fun ActivityImage(
    resource: DrawableResource,
    modifier: Modifier = Modifier,
    overlay: Boolean = true,
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(resource),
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
                            0.45f to ActivityColors.Surface.copy(alpha = 0.18f),
                            1f to ActivityColors.Surface.copy(alpha = 0.96f),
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
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                ),
                color = ActivityColors.Text,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ActivityColors.TextMuted,
                )
            }
        }
        if (onSeeAll != null) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onSeeAll)
                    .padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.activity_see_all),
                    style = MaterialTheme.typography.labelMedium,
                    color = ActivityColors.Lime,
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ActivityColors.Lime,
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
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(24.dp),
                tintTop = ActivityColors.Surface.copy(alpha = 0.86f),
                tintBottom = ActivityColors.Background.copy(alpha = 0.92f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.22f),
                        ActivityColors.Border.copy(alpha = 0.70f),
                    ),
                ),
                shadowRadius = 14.dp,
                sheenAlpha = 0.05f,
            )
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(194.dp)) {
            ActivityImage(resource = activity.image, modifier = Modifier.fillMaxSize())
            ActivityPill(
                text = activity.durationLabel,
                icon = Icons.Outlined.Schedule,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(ActivityColors.Lime),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = activity.activityIcon,
                    contentDescription = null,
                    tint = ActivityColors.Background,
                    modifier = Modifier.size(25.dp),
                )
            }
        }
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 12.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ActivityColors.Text,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activity.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ActivityColors.TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ActivityCircleButton(
                icon = Icons.Default.KeyboardArrowRight,
                contentDescription = activity.title,
                onClick = onClick,
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(48.dp)
                    .then(Modifier),
                tint = ActivityColors.Background,
                container = ActivityColors.Lime,
                border = ActivityColors.Lime,
            )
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
) {
    Column(
        modifier = modifier
            .width(156.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(20.dp),
                tintTop = ActivityColors.Surface.copy(alpha = 0.82f),
                tintBottom = ActivityColors.Background.copy(alpha = 0.88f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.20f),
                        ActivityColors.Border.copy(alpha = 0.60f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = 0.05f,
            )
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(125.dp)) {
            ActivityImage(resource = activity.image, modifier = Modifier.fillMaxSize())
            ActivityPill(
                text = activity.durationLabel,
                icon = Icons.Outlined.Schedule,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(9.dp)
                    .size(35.dp)
                    .clip(CircleShape)
                    .background(ActivityColors.Surface.copy(alpha = 0.9f))
                    .border(1.dp, ActivityColors.Lime.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = activity.activityIcon,
                    contentDescription = null,
                    tint = ActivityColors.Lime,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Row(
            modifier = Modifier.padding(start = 11.dp, top = 9.dp, end = 7.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ActivityColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activity.shortDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = ActivityColors.TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(
                        if (favorite) Res.string.activity_favorite_remove else Res.string.activity_favorite_add,
                    ),
                    tint = if (favorite) ActivityColors.Lime else ActivityColors.Text,
                    modifier = Modifier.size(20.dp),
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
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 268.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ActivityColors.Surface)
            .border(1.dp, ActivityColors.Border.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
            ActivityImage(resource = activity.image, modifier = Modifier.fillMaxSize())
            ActivityPill(
                text = activity.durationLabel,
                icon = Icons.Outlined.Schedule,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(9.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(ActivityColors.Surface.copy(alpha = 0.92f))
                    .border(1.dp, ActivityColors.Lime.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = activity.activityIcon,
                    contentDescription = null,
                    tint = ActivityColors.Lime,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(start = 11.dp, top = 8.dp, end = 8.dp, bottom = 12.dp)) {
            Text(
                text = activity.categoryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = ActivityColors.TextFaint,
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
                    color = ActivityColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (favorite) Res.string.activity_favorite_remove else Res.string.activity_favorite_add,
                        ),
                        tint = if (favorite) ActivityColors.Lime else ActivityColors.TextMuted,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = activity.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = ActivityColors.TextMuted,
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) ActivityColors.Lime else ActivityColors.Border)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ActivityColors.Background,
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
            color = ActivityColors.Background,
        )
    }
}

@Composable
internal fun ActivityEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(24.dp),
                tintTop = ActivityColors.Surface.copy(alpha = 0.78f),
                tintBottom = ActivityColors.Background.copy(alpha = 0.84f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.18f),
                        ActivityColors.Border.copy(alpha = 0.45f),
                    ),
                ),
                shadowRadius = 12.dp,
                sheenAlpha = 0.05f,
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Outlined.Star,
            contentDescription = null,
            tint = ActivityColors.Lime,
            modifier = Modifier.size(28.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ActivityColors.Text,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = ActivityColors.TextMuted,
        )
    }
}
