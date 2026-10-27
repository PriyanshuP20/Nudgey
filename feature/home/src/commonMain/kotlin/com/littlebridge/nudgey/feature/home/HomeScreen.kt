package com.littlebridge.nudgey.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.theme.BorderMist
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.GrowthGreen
import com.littlebridge.nudgey.core.designsystem.theme.Ink
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyEmerald
import com.littlebridge.nudgey.core.designsystem.theme.Slate
import com.littlebridge.nudgey.core.designsystem.theme.SoftCoral
import com.littlebridge.nudgey.core.designsystem.theme.SoftMint
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas
import com.littlebridge.nudgey.feature.home.resources.Res as HomeRes
import com.littlebridge.nudgey.feature.home.resources.nudgey_home_card_bg
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val ActivityMint = Color(0xFFE8F8EC)
private val ActivityCream = Color(0xFFFFF3DA)
private val ActivityLavender = Color(0xFFF1EAFF)
private val ActivityPink = Color(0xFFFFE9EF)
private val ReadAmber = Color(0xFFF2A93B)
private val MusicViolet = Color(0xFF7C5CFF)
private val StretchCoral = Color(0xFFEB5A7A)

private data class HomeActivity(
    val id: String,
    val title: String,
    val duration: String,
    val icon: ImageVector,
    val tint: Color,
    val background: Color,
)

@Composable
fun HomeScreen(
    dateLabel: String,
    focusMinutesToday: Int = 0,
    streakDays: Int = 0,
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
            tint = NudgeyEmerald,
            background = ActivityMint,
        ),
        HomeActivity(
            id = "read",
            title = stringResource(Res.string.home_activity_read),
            duration = stringResource(Res.string.home_activity_read_duration),
            icon = Icons.Outlined.MenuBook,
            tint = ReadAmber,
            background = ActivityCream,
        ),
        HomeActivity(
            id = "music",
            title = stringResource(Res.string.home_activity_music),
            duration = stringResource(Res.string.home_activity_music_duration),
            icon = Icons.Outlined.MusicNote,
            tint = MusicViolet,
            background = ActivityLavender,
        ),
        HomeActivity(
            id = "stretch",
            title = stringResource(Res.string.home_activity_stretch),
            duration = stringResource(Res.string.home_activity_stretch_duration),
            icon = Icons.Outlined.SelfImprovement,
            tint = StretchCoral,
            background = ActivityPink,
        ),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCanvas)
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
            onNotificationsClick = onNotificationsClick,
            onProfileClick = onProfileClick,
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelMedium,
            color = Slate,
            letterSpacing = 1.2.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.home_headline_top),
            style = MaterialTheme.typography.displayMedium,
            color = Ink,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = stringResource(Res.string.home_headline_bottom),
                style = MaterialTheme.typography.displayMedium,
                color = Ink,
            )
            LeafAccent(modifier = Modifier.padding(start = 6.dp, bottom = 6.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.home_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = Slate,
        )

        Spacer(modifier = Modifier.height(14.dp))
        FocusCard(onStartFocus = onStartFocus)

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(
                icon = Icons.Outlined.Schedule,
                tint = NudgeyEmerald,
                container = SoftMint,
                value = stringResource(Res.string.home_minutes_value, focusMinutesToday),
                label = stringResource(Res.string.home_focus_time_today),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                icon = Icons.Outlined.LocalFireDepartment,
                tint = WarmAmber,
                container = Color(0xFFFFF0DB),
                value = pluralStringResource(Res.plurals.home_days_value, streakDays, streakDays),
                label = stringResource(Res.string.home_current_streak),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.home_try_instead),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onSeeAllActivities)
                    .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.home_see_all),
                    style = MaterialTheme.typography.labelMedium,
                    color = NudgeyEmerald,
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = NudgeyEmerald,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            activities.forEach { activity ->
                ActivityCard(
                    activity = activity,
                    onClick = { onActivityClick(activity.id) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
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
                color = Ink,
            )
            Text(
                text = stringResource(Res.string.home_brand_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = Slate,
            )
        }
        IconButton(onClick = onNotificationsClick) {
            Box {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = stringResource(Res.string.home_notifications),
                    tint = Ink,
                    modifier = Modifier.size(24.dp),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SoftCoral),
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFDDE6EE))
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = stringResource(Res.string.home_profile),
                tint = Ink,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun FocusCard(onStartFocus: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ForestNight),
    ) {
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
                        0.5f to ForestNight.copy(alpha = 0.92f),
                        0.82f to ForestNight.copy(alpha = 0.45f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(Res.string.home_start_break),
                style = MaterialTheme.typography.labelMedium,
                color = ElectricLime,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.home_hero_title, 10),
                modifier = Modifier.widthIn(max = 250.dp),
                style = MaterialTheme.typography.headlineLarge,
                color = WarmCanvas,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.home_hero_body),
                modifier = Modifier.widthIn(max = 240.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmCanvas.copy(alpha = 0.82f),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(ElectricLime, GrowthGreen)))
                    .clickable(onClick = onStartFocus),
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
                        style = MaterialTheme.typography.labelLarge,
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
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroChip(
                    icon = Icons.Outlined.Schedule,
                    text = stringResource(Res.string.home_chip_minutes, 10),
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

@Composable
private fun HeroChip(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(ForestNight.copy(alpha = 0.5f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = WarmCanvas.copy(alpha = 0.85f),
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = WarmCanvas.copy(alpha = 0.9f),
            maxLines = 1,
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    tint: Color,
    container: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BorderMist),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ActivityCard(
    activity: HomeActivity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(activity.background)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.58f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = activity.icon,
                contentDescription = null,
                tint = activity.tint,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = activity.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Ink,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.heightIn(min = 22.dp),
        )
        Text(
            text = activity.duration,
            style = MaterialTheme.typography.labelSmall,
            color = Slate,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun LeafAccent(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(30.dp)) {
        rotate(degrees = -28f) {
            drawOval(
                color = NudgeyEmerald,
                topLeft = Offset(size.width * 0.18f, size.height * 0.05f),
                size = Size(size.width * 0.5f, size.height * 0.72f),
            )
        }
        drawCircle(
            color = Color(0xFFFFC64D),
            radius = size.width * 0.07f,
            center = Offset(size.width * 0.9f, size.height * 0.88f),
        )
    }
}
