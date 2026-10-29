package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import com.kashif_e.backdrop.effects.colorControls
import com.kashif_e.backdrop.effects.lens
import com.kashif_e.backdrop.effects.vibrancy
import com.kashif_e.backdrop.highlight.Highlight
import com.kashif_e.backdrop.shadow.InnerShadow
import com.kashif_e.backdrop.shadow.Shadow
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.GrowthGreen
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.feature.home.resources.Res as HomeRes
import com.littlebridge.nudgey.feature.home.resources.home_activity_music
import com.littlebridge.nudgey.feature.home.resources.home_activity_read
import com.littlebridge.nudgey.feature.home.resources.home_activity_stretch
import com.littlebridge.nudgey.feature.home.resources.home_activity_walk
import com.littlebridge.nudgey.feature.home.resources.home_forest_bg
import com.littlebridge.nudgey.feature.home.resources.nudgey_home_card_bg
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val HomeBackground = Color(0xFF03130F)
private val HomeSurface = Color(0xFF081F16)
private val HomeSurfaceRaised = Color(0xFF0B291E)
private val HomeBorder = Color(0xFF1A5B3E)
private val HomeText = Color(0xFFF4F8F4)
private val HomeMuted = Color(0xFFAEC5B6)
private val HomeFaint = Color(0xFF789888)
private val HomeLime = Color(0xFFA3F75A)

private data class HomeActivity(
    val id: String,
    val title: String,
    val duration: String,
    val icon: ImageVector,
    val tint: Color,
    val image: DrawableResource,
)

@Composable
fun HomeScreen(
    dateLabel: String,
    focusMinutesToday: Int = 0,
    streakDays: Int = 0,
    focusDurationMinutes: Int = 25,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onStartFocus: () -> Unit = {},
    onSeeAllActivities: () -> Unit = {},
    onActivityClick: (String) -> Unit = {},
) {
    val activities = listOf(
        HomeActivity(
            id = "walk",
            title = stringResource(Res.string.home_activity_walk),
            duration = stringResource(Res.string.home_activity_walk_duration),
            icon = Icons.Outlined.DirectionsWalk,
            tint = HomeLime,
            image = HomeRes.drawable.home_activity_walk,
        ),
        HomeActivity(
            id = "read",
            title = stringResource(Res.string.home_activity_read),
            duration = stringResource(Res.string.home_activity_read_duration),
            icon = Icons.Outlined.MenuBook,
            tint = Color(0xFFFFC15E),
            image = HomeRes.drawable.home_activity_read,
        ),
        HomeActivity(
            id = "music",
            title = stringResource(Res.string.home_activity_music),
            duration = stringResource(Res.string.home_activity_music_duration),
            icon = Icons.Outlined.MusicNote,
            tint = Color(0xFFB8A2FF),
            image = HomeRes.drawable.home_activity_music,
        ),
        HomeActivity(
            id = "stretch",
            title = stringResource(Res.string.home_activity_stretch),
            duration = stringResource(Res.string.home_activity_stretch_duration),
            icon = Icons.Outlined.SelfImprovement,
            tint = Color(0xFFFF8FA3),
            image = HomeRes.drawable.home_activity_stretch,
        ),
    )

    val homeBackdrop = rememberLayerBackdrop()

    Box(modifier = modifier.fillMaxSize().background(HomeBackground)) {
        HomeBackdrop(modifier = Modifier.layerBackdrop(homeBackdrop))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                    ),
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 24.dp + bottomContentPadding),
        ) {
            HomeHeader(
                backdrop = homeBackdrop,
                onNotificationsClick = onNotificationsClick,
                onProfileClick = onProfileClick,
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = HomeMuted,
                letterSpacing = 1.2.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.home_headline_top),
                style = MaterialTheme.typography.displayMedium,
                color = HomeText,
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stringResource(Res.string.home_headline_for) + " ",
                    style = MaterialTheme.typography.displayMedium,
                    color = HomeText,
                )
                Text(
                    text = stringResource(Res.string.home_headline_life),
                    style = MaterialTheme.typography.displayMedium,
                    color = HomeLime,
                )
                LeafAccent(modifier = Modifier.padding(start = 6.dp, bottom = 6.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = HomeMuted,
            )

            Spacer(modifier = Modifier.height(16.dp))
            FocusCard(
                onStartFocus = onStartFocus,
                focusDurationMinutes = focusDurationMinutes,
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatCard(
                    backdrop = homeBackdrop,
                    icon = Icons.Outlined.Schedule,
                    tint = HomeLime,
                    container = Color(0xFF123A29),
                    value = stringResource(Res.string.home_minutes_value, focusMinutesToday),
                    label = stringResource(Res.string.home_focus_time_today),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    backdrop = homeBackdrop,
                    icon = Icons.Outlined.LocalFireDepartment,
                    tint = WarmAmber,
                    container = Color(0xFF3A2B16),
                    value = pluralStringResource(Res.plurals.home_days_value, streakDays, streakDays),
                    label = stringResource(Res.string.home_current_streak),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.home_try_instead),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = HomeText,
                )
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onSeeAllActivities)
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.home_see_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = HomeLime,
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = HomeLime,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                items(activities, key = { it.id }) { activity ->
                    ActivityCard(
                        backdrop = homeBackdrop,
                        activity = activity,
                        onClick = { onActivityClick(activity.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBackdrop(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().background(HomeBackground)) {
        Image(
            painter = painterResource(HomeRes.drawable.home_forest_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to HomeBackground.copy(alpha = 0.30f),
                        0.34f to HomeBackground.copy(alpha = 0.44f),
                        0.68f to HomeBackground.copy(alpha = 0.78f),
                        1f to HomeBackground.copy(alpha = 0.97f),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            HomeBackground.copy(alpha = 0.46f),
                            Color.Transparent,
                            HomeBackground.copy(alpha = 0.30f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun HomeHeader(
    backdrop: Backdrop,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NudgeyLogo(size = 56.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.brand_name),
                style = MaterialTheme.typography.titleLarge,
                color = HomeText,
            )
            Text(
                text = stringResource(Res.string.home_brand_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = HomeMuted,
            )
        }
        Box {
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier
                    .size(48.dp)
                    .homeGlassCircle(backdrop)
                    .clip(CircleShape)
                    .border(1.dp, HomeBorder.copy(alpha = 0.8f), CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = stringResource(Res.string.home_notifications),
                    tint = HomeText,
                    modifier = Modifier.size(23.dp),
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF6B6B)),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .homeGlassCircle(backdrop)
                .clip(CircleShape)
                .border(1.dp, Color(0xFF8A9A90).copy(alpha = 0.8f), CircleShape)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = stringResource(Res.string.home_profile),
                tint = Color(0xFFE1E9E3),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun FocusCard(
    onStartFocus: () -> Unit,
    focusDurationMinutes: Int,
) {
    FocusCardSurface(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(HomeRes.drawable.nudgey_home_card_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to ForestNight,
                            0.42f to ForestNight.copy(alpha = 0.94f),
                            0.72f to ForestNight.copy(alpha = 0.56f),
                            1f to Color.Transparent,
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.72f to ForestNight.copy(alpha = 0.32f),
                            1f to ForestNight.copy(alpha = 0.72f),
                        ),
                    ),
            )
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(Res.string.home_start_break),
                    style = MaterialTheme.typography.labelMedium,
                    color = HomeLime,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.home_hero_title, focusDurationMinutes),
                    modifier = Modifier.widthIn(max = 255.dp),
                    style = MaterialTheme.typography.headlineLarge,
                    color = HomeText,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.home_hero_body),
                    modifier = Modifier.widthIn(max = 265.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = HomeText.copy(alpha = 0.86f),
                )
                Spacer(modifier = Modifier.height(16.dp))
                StartFocusButton(onClick = onStartFocus)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroChip(
                        icon = Icons.Outlined.Schedule,
                        text = stringResource(Res.string.home_chip_minutes, focusDurationMinutes),
                    )
                    HeroChip(
                        icon = Icons.Outlined.NotificationsOff,
                        text = stringResource(Res.string.home_chip_no_distractions),
                    )
                    HeroChip(
                        icon = Icons.Outlined.SelfImprovement,
                        text = stringResource(Res.string.home_chip_calmer),
                    )
                }
            }
        }
    }
}

@Composable
private fun StartFocusButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(stiffness = 600f, dampingRatio = 0.78f),
        label = "startFocusScale",
    )
    val elevation by animateDpAsState(
        targetValue = if (pressed) 2.dp else 7.dp,
        label = "startFocusElevation",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation = elevation, shape = RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(ElectricLime, GrowthGreen)))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ForestNight),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = ElectricLime,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(Res.string.home_start_focus),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ForestNight,
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = ForestNight,
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
    }
}

@Composable
private fun HeroChip(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(50))
            .background(ForestNight.copy(alpha = 0.58f))
            .border(1.dp, HomeBorder.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = HomeText.copy(alpha = 0.78f),
            modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = HomeText.copy(alpha = 0.86f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatCard(
    backdrop: Backdrop,
    icon: ImageVector,
    tint: Color,
    container: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = 82.dp)
            .homeGlassCard(
                backdrop = backdrop,
                shape = RoundedCornerShape(20.dp),
                tintTop = HomeSurfaceRaised.copy(alpha = 0.22f),
                tintBottom = HomeSurface.copy(alpha = 0.30f),
                blurRadius = 10.dp,
                lensHeight = 18.dp,
                lensAmount = 24.dp,
                shadowRadius = 10.dp,
            )
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFD8FFE1).copy(alpha = 0.55f),
                        HomeBorder.copy(alpha = 0.72f),
                    ),
                ),
                shape = RoundedCornerShape(20.dp),
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = HomeText,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = HomeMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActivityCard(
    backdrop: Backdrop,
    activity: HomeActivity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(84.dp)
            .homeGlassCard(
                backdrop = backdrop,
                shape = RoundedCornerShape(18.dp),
                tintTop = HomeSurface.copy(alpha = 0.14f),
                tintBottom = HomeSurface.copy(alpha = 0.26f),
                blurRadius = 8.dp,
                lensHeight = 12.dp,
                lensAmount = 18.dp,
                shadowRadius = 8.dp,
            )
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFD8FFE1).copy(alpha = 0.52f),
                        HomeBorder.copy(alpha = 0.68f),
                    ),
                ),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(92.dp)) {
            Image(
                painter = painterResource(activity.image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.55f to HomeSurface.copy(alpha = 0.16f),
                            1f to HomeSurface.copy(alpha = 0.92f),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(HomeSurface.copy(alpha = 0.9f))
                    .border(1.dp, activity.tint.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = activity.icon,
                    contentDescription = null,
                    tint = activity.tint,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.05f),
                        0.35f to Color.Transparent,
                    ),
                )
                .padding(horizontal = 9.dp, vertical = 9.dp),
        ) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = HomeText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.heightIn(min = 30.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = activity.duration,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = HomeFaint,
                maxLines = 1,
            )
        }
    }
}

private fun Modifier.homeGlassCircle(backdrop: Backdrop): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = { CircleShape },
    effects = {
        vibrancy()
        colorControls(
            brightness = -0.05f,
            contrast = 1.08f,
            saturation = 1.18f,
        )
        blur(radius = 8.dp.toPx())
        lens(
            refractionHeight = 10.dp.toPx(),
            refractionAmount = 14.dp.toPx(),
            depthEffect = true,
            chromaticAberration = true,
        )
    },
    highlight = {
        Highlight.Ambient.copy(
            width = 1.dp,
            blurRadius = 1.dp,
            alpha = 0.92f,
        )
    },
    shadow = {
        Shadow(
            radius = 8.dp,
            color = Color.Black.copy(alpha = 0.32f),
        )
    },
    innerShadow = {
        InnerShadow(
            radius = 6.dp,
            color = Color.Black.copy(alpha = 0.18f),
        )
    },
    onDrawSurface = {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    HomeSurfaceRaised.copy(alpha = 0.34f),
                    HomeSurface.copy(alpha = 0.42f),
                ),
            ),
        )
    },
)

private fun Modifier.homeGlassCard(
    backdrop: Backdrop,
    shape: Shape,
    tintTop: Color,
    tintBottom: Color,
    blurRadius: Dp,
    lensHeight: Dp,
    lensAmount: Dp,
    shadowRadius: Dp,
): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = { shape },
    effects = {
        vibrancy()
        colorControls(
            brightness = -0.04f,
            contrast = 1.08f,
            saturation = 1.16f,
        )
        blur(radius = blurRadius.toPx())
        lens(
            refractionHeight = lensHeight.toPx(),
            refractionAmount = lensAmount.toPx(),
            depthEffect = true,
            chromaticAberration = true,
        )
    },
    highlight = {
        Highlight.Ambient.copy(
            width = 1.dp,
            blurRadius = 1.dp,
            alpha = 0.92f,
        )
    },
    shadow = {
        Shadow(
            radius = shadowRadius,
            color = Color.Black.copy(alpha = 0.30f),
        )
    },
    innerShadow = {
        InnerShadow(
            radius = shadowRadius,
            color = Color.Black.copy(alpha = 0.16f),
        )
    },
    onDrawSurface = {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(tintTop, tintBottom),
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.11f),
                    Color.Transparent,
                ),
                center = Offset.Zero,
                radius = size.width * 0.9f,
            ),
        )
        drawRect(Color.White.copy(alpha = 0.025f))
    },
)

@Composable
private fun LeafAccent(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(28.dp)) {
        rotate(degrees = -28f) {
            drawOval(
                color = HomeLime,
                topLeft = Offset(size.width * 0.18f, size.height * 0.05f),
                size = Size(size.width * 0.5f, size.height * 0.72f),
            )
        }
        drawCircle(
            color = Color(0xFFFFC64D),
            radius = size.width * 0.065f,
            center = Offset(size.width * 0.9f, size.height * 0.88f),
        )
    }
}
