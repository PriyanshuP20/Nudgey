package com.littlebridge.nudgey.feature.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.profile_avatar
import com.littlebridge.nudgey.feature.settings.resources.profile_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private enum class ProfilePanel {
    Achievements,
    Statistics,
    History,
    Goals,
    Tree,
    Details,
}

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    onBack: () -> Unit = {},
    onSettingsClick: (() -> Unit)? = null,
    onPickAvatar: () -> Unit = {},
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var panel by remember { mutableStateOf<ProfilePanel?>(null) }
    val accountName = state.accountName?.takeIf { it.isNotBlank() }
        ?: state.accountEmail?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: stringResource(Res.string.profile_guest_name)
    val accountEmail = state.accountEmail?.takeIf { it.isNotBlank() }

    SettingsPage(modifier = modifier) {
        ProfileHero(
            name = accountName,
            email = accountEmail,
            localAvatarPath = state.localAvatarPath,
            photoUrl = state.accountPhotoUrl,
            onBack = onBack,
            onDetails = { panel = ProfilePanel.Details },
            onSettings = onSettingsClick,
        )
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Spacer(modifier = Modifier.height(12.dp))
            ProfileStatsCard(state)
            Spacer(modifier = Modifier.height(16.dp))
            FocusTreeCard(
                state = state,
                onClick = { panel = ProfilePanel.Tree },
            )
            Spacer(modifier = Modifier.height(16.dp))
            ProfileQuoteCard()
            Spacer(modifier = Modifier.height(16.dp))
            GlassSection {
                SettingsRow(
                    title = stringResource(Res.string.profile_achievements),
                    subtitle = stringResource(Res.string.profile_achievements_desc),
                    onClick = { panel = ProfilePanel.Achievements },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.EmojiEvents,
                            tint = SettingsColors.Gold,
                            container = Color(0xFF382D12),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.profile_statistics),
                    subtitle = stringResource(Res.string.profile_statistics_desc),
                    onClick = { panel = ProfilePanel.Statistics },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.BarChart,
                            tint = SettingsColors.Lime,
                            container = Color(0xFF183D26),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.profile_history),
                    subtitle = stringResource(Res.string.profile_history_desc),
                    onClick = { panel = ProfilePanel.History },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.History,
                            tint = SettingsColors.Blue,
                            container = Color(0xFF1A2D45),
                        )
                    },
                )
                SettingsDivider()
                SettingsRow(
                    title = stringResource(Res.string.profile_goals),
                    subtitle = stringResource(Res.string.profile_goals_desc),
                    onClick = { panel = ProfilePanel.Goals },
                    leading = {
                        SettingsIconTile(
                            icon = Icons.Outlined.TrackChanges,
                            tint = SettingsColors.Purple,
                            container = Color(0xFF2C1D43),
                        )
                    },
                )
            }
            Spacer(modifier = Modifier.height(24.dp + bottomContentPadding))
        }
    }

    when (panel) {
        ProfilePanel.Achievements -> AchievementsDialog(state, onDismiss = { panel = null })
        ProfilePanel.Statistics -> StatisticsDialog(state, onDismiss = { panel = null })
        ProfilePanel.History -> HistoryDialog(state, onDismiss = { panel = null })
        ProfilePanel.Goals -> GoalsDialog(
            state = state,
            onSelect = viewModel::setDailyGoal,
            onDismiss = { panel = null },
        )
        ProfilePanel.Tree -> FocusTreeDialog(state, onDismiss = { panel = null })
        ProfilePanel.Details -> ProfileDetailsDialog(
            state = state,
            name = accountName,
            email = accountEmail,
            onPickAvatar = onPickAvatar,
            onRemoveAvatar = viewModel::removeAvatar,
            onSaveName = viewModel::updateDisplayName,
            onClearError = viewModel::clearProfileError,
            onDismiss = { panel = null },
        )
        null -> Unit
    }
}

@Composable
private fun ProfileHero(
    name: String,
    email: String?,
    localAvatarPath: String?,
    photoUrl: String?,
    onBack: () -> Unit,
    onDetails: () -> Unit,
    onSettings: (() -> Unit)?,
) {
    val editLabel = stringResource(Res.string.profile_edit)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(316.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 26.dp)
                .size(260.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            SettingsColors.Lime.copy(alpha = 0.20f),
                            SettingsColors.Green.copy(alpha = 0.05f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        SettingsHeroBackButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 18.dp, top = 10.dp)
                .align(Alignment.TopStart),
        )
        if (onSettings != null) {
            ProfileHeroSettingsButton(
                onClick = onSettings,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(end = 18.dp, top = 10.dp)
                    .align(Alignment.TopEnd),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 62.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.size(128.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = 24.dp,
                            shape = CircleShape,
                            ambientColor = SettingsColors.Lime.copy(alpha = 0.35f),
                            spotColor = SettingsColors.Lime.copy(alpha = 0.3f),
                        )
                        .clip(CircleShape)
                        .background(SettingsColors.Lime.copy(alpha = 0.10f))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(SettingsColors.Lime, SettingsColors.Teal.copy(alpha = 0.55f)),
                            ),
                            shape = CircleShape,
                        )
                        .padding(4.dp)
                        .clip(CircleShape),
                ) {
                    ProfileAvatarImage(
                        localPath = localAvatarPath,
                        photoUrl = photoUrl,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .nudgeyStaticGlass(
                            shape = CircleShape,
                            tintTop = Color.Transparent,
                            tintBottom = Color.Transparent,
                            borderBrush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.38f),
                                    SettingsColors.Lime.copy(alpha = 0.28f),
                                ),
                            ),
                            shadowRadius = 0.dp,
                            sheenAlpha = 0.10f,
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SettingsColors.Lime)
                        .border(3.dp, SettingsColors.Background, CircleShape)
                        .clickable(role = Role.Button, onClick = onDetails)
                        .semantics { contentDescription = editLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = ForestNight,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Text(
                text = name,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 31.sp,
                ),
                color = SettingsColors.Text,
            )
            Text(
                text = email ?: stringResource(Res.string.profile_tagline),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = SettingsColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProfileHeroSettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(Res.string.settings_title)
    val backdrop = LocalSettingsGlassBackdrop.current
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassCircle(backdrop)
    } else {
        Modifier
            .clip(CircleShape)
            .background(SettingsColors.GlassSoft)
    }
    Box(
        modifier = modifier
            .size(44.dp)
            .then(surfaceModifier)
            .clip(CircleShape)
            .border(1.dp, SettingsColors.BorderSoft, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = null,
            tint = SettingsColors.Text,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun ProfileStatsCard(state: ProfileUiState) {
    GlassSection {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileStat(
                icon = Icons.Outlined.Eco,
                tint = SettingsColors.Lime,
                value = state.totalSessions.toString(),
                label = stringResource(Res.string.profile_stat_sessions),
                modifier = Modifier.weight(1f),
            )
            StatDivider()
            ProfileStat(
                icon = Icons.Outlined.BarChart,
                tint = SettingsColors.Teal,
                value = focusTimeLabel(state.totalMinutes),
                label = stringResource(Res.string.profile_stat_focus_time),
                modifier = Modifier.weight(1f),
            )
            StatDivider()
            ProfileStat(
                icon = Icons.Outlined.LocalFireDepartment,
                tint = SettingsColors.Coral,
                value = state.currentStreak.toString(),
                label = stringResource(Res.string.profile_stat_day_streak),
                modifier = Modifier.weight(1f),
            )
            StatDivider()
            ProfileStat(
                icon = Icons.Outlined.EmojiEvents,
                tint = SettingsColors.Gold,
                value = state.bestStreak.toString(),
                label = stringResource(Res.string.profile_stat_best_streak),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ProfileStat(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 22.sp,
            ),
            color = SettingsColors.Text,
            maxLines = 1,
        )
        Text(
            text = label,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
            color = SettingsColors.TextMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(48.dp)
            .background(Color.White.copy(alpha = 0.08f)),
    )
}

@Composable
private fun FocusTreeCard(
    state: ProfileUiState,
    onClick: () -> Unit,
) {
    val progress = (state.treeProgressSessions.toFloat() / state.treeTargetSessions).coerceIn(0f, 1f)
    val backdrop = LocalSettingsGlassBackdrop.current
    val surfaceModifier = if (backdrop != null) {
        Modifier.settingsGlassSurface(
            backdrop = backdrop,
            shape = SettingsCardShape,
            tintTop = Color(0xFF0B2B20).copy(alpha = 0.34f),
            tintBottom = Color(0xFF0A1F16).copy(alpha = 0.42f),
            blurRadius = 14.dp,
            lensHeight = 22.dp,
            lensAmount = 28.dp,
            shadowRadius = 18.dp,
            shadowColor = Color.Black.copy(alpha = 0.30f),
        )
    } else {
        Modifier
            .shadow(
                elevation = 18.dp,
                shape = SettingsCardShape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.30f),
            )
            .clip(SettingsCardShape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0B2B20), Color(0xFF113B22), Color(0xFF0A1F16)),
                ),
            )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(202.dp)
            .then(surfaceModifier)
            .clip(SettingsCardShape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(SettingsColors.Teal.copy(alpha = 0.50f), SettingsColors.BorderSoft),
                ),
                shape = SettingsCardShape,
            )
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Image(
            painter = painterResource(SettingsRes.drawable.profile_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomEnd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(232.dp)
                .height(188.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFF082018).copy(alpha = 0.94f),
                        0.52f to Color(0xFF0A2A1E).copy(alpha = 0.72f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.67f)
                .padding(start = 18.dp, top = 16.dp, bottom = 14.dp, end = 8.dp),
        ) {
            Text(
                text = stringResource(Res.string.profile_tree_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                ),
                color = SettingsColors.Text,
            )
            Text(
                text = stringResource(Res.string.profile_tree_body),
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                color = SettingsColors.TextMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(
                    Res.string.profile_tree_level,
                    state.treeLevel,
                    treeStageLabel(state.treeStage),
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                color = SettingsColors.Lime,
                maxLines = 1,
            )
            Row(
                modifier = Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        Res.string.profile_tree_progress,
                        state.treeProgressSessions,
                        state.treeTargetSessions,
                    ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = SettingsColors.TextMuted,
                )
                SettingsChevron()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(SettingsColors.Lime, SettingsColors.Green),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun ProfileQuoteCard() {
    GlassSection {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.FormatQuote,
                contentDescription = null,
                tint = SettingsColors.Gold,
                modifier = Modifier.size(34.dp),
            )
            Text(
                text = stringResource(Res.string.focus_quote),
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 24.sp,
                ),
                color = SettingsColors.Text,
            )
            Icon(
                imageVector = Icons.Outlined.Eco,
                contentDescription = null,
                tint = SettingsColors.Green.copy(alpha = 0.28f),
                modifier = Modifier.size(38.dp),
            )
        }
    }
}

@Composable
private fun AchievementsDialog(
    state: ProfileUiState,
    onDismiss: () -> Unit,
) {
    val achievements = listOf(
        Achievement(
            icon = Icons.Outlined.Eco,
            tint = SettingsColors.Lime,
            title = stringResource(Res.string.profile_achievement_first_title),
            description = stringResource(Res.string.profile_achievement_first_desc),
            unlocked = state.totalSessions >= 1,
        ),
        Achievement(
            icon = Icons.Outlined.EmojiEvents,
            tint = SettingsColors.Gold,
            title = stringResource(Res.string.profile_achievement_ten_title),
            description = stringResource(Res.string.profile_achievement_ten_desc),
            unlocked = state.totalSessions >= 10,
        ),
        Achievement(
            icon = Icons.Outlined.Timer,
            tint = SettingsColors.Teal,
            title = stringResource(Res.string.profile_achievement_hour_title),
            description = stringResource(Res.string.profile_achievement_hour_desc),
            unlocked = state.totalMinutes >= 60,
        ),
        Achievement(
            icon = Icons.Outlined.LocalFireDepartment,
            tint = SettingsColors.Coral,
            title = stringResource(Res.string.profile_achievement_week_title),
            description = stringResource(Res.string.profile_achievement_week_desc),
            unlocked = state.bestStreak >= 7,
        ),
        Achievement(
            icon = Icons.Outlined.WorkspacePremium,
            tint = SettingsColors.Purple,
            title = stringResource(Res.string.profile_achievement_twenty_five_title),
            description = stringResource(Res.string.profile_achievement_twenty_five_desc),
            unlocked = state.totalSessions >= 25,
        ),
        Achievement(
            icon = Icons.Outlined.Star,
            tint = SettingsColors.Gold,
            title = stringResource(Res.string.profile_achievement_century_title),
            description = stringResource(Res.string.profile_achievement_century_desc),
            unlocked = state.totalSessions >= 100,
        ),
    )
    val unlocked = achievements.count { it.unlocked }
    NudgeySettingsDialog(
        title = stringResource(Res.string.profile_achievements_title),
        onDismiss = onDismiss,
    ) {
        SettingsDialogBody(
            stringResource(Res.string.profile_achievements_progress, unlocked, achievements.size),
        )
        Spacer(modifier = Modifier.height(10.dp))
        achievements.forEach { achievement ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingsIconTile(
                    icon = achievement.icon,
                    tint = if (achievement.unlocked) achievement.tint else SettingsColors.TextFaint,
                    container = if (achievement.unlocked) {
                        achievement.tint.copy(alpha = 0.16f)
                    } else {
                        Color.White.copy(alpha = 0.04f)
                    },
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (achievement.unlocked) SettingsColors.Text else SettingsColors.TextMuted,
                    )
                    Text(
                        text = achievement.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = SettingsColors.TextFaint,
                    )
                }
                Icon(
                    imageVector = if (achievement.unlocked) Icons.Filled.Check else Icons.Outlined.Lock,
                    contentDescription = if (achievement.unlocked) {
                        stringResource(Res.string.profile_achievement_unlocked)
                    } else {
                        stringResource(Res.string.profile_achievement_locked)
                    },
                    tint = if (achievement.unlocked) SettingsColors.Lime else SettingsColors.TextFaint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private data class Achievement(
    val icon: ImageVector,
    val tint: Color,
    val title: String,
    val description: String,
    val unlocked: Boolean,
)

@Composable
private fun StatisticsDialog(
    state: ProfileUiState,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(
        title = stringResource(Res.string.profile_statistics_title),
        onDismiss = onDismiss,
    ) {
        StatLine(stringResource(Res.string.profile_stat_sessions), state.totalSessions.toString())
        StatLine(stringResource(Res.string.profile_stat_focus_time), focusTimeLabel(state.totalMinutes))
        StatLine(stringResource(Res.string.profile_stat_day_streak), state.currentStreak.toString())
        StatLine(stringResource(Res.string.profile_stat_best_streak), state.bestStreak.toString())
        StatLine(
            stringResource(Res.string.profile_goal_title),
            stringResource(Res.string.profile_goal_progress, state.sessionsToday, state.dailyGoalSessions),
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(Res.string.profile_statistics_weekly),
            style = MaterialTheme.typography.labelMedium,
            color = SettingsColors.TextMuted,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (state.totalSessions == 0) {
            SettingsDialogBody(stringResource(Res.string.profile_statistics_empty))
        } else {
            WeeklyBars(values = state.weeklyMinutes)
        }
        Spacer(modifier = Modifier.height(18.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = SettingsColors.TextMuted)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = SettingsColors.Text,
        )
    }
}

@Composable
private fun WeeklyBars(values: List<Int>) {
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(
        modifier = Modifier.fillMaxWidth().height(112.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        values.forEach { minutes ->
            val fraction = (minutes.toFloat() / max).coerceIn(0.04f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = 0.035f)),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(fraction)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(SettingsColors.Lime, SettingsColors.Green.copy(alpha = 0.55f)),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun HistoryDialog(
    state: ProfileUiState,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(
        title = stringResource(Res.string.profile_history_title),
        onDismiss = onDismiss,
    ) {
        if (state.recentSessions.isEmpty()) {
            SettingsDialogBody(stringResource(Res.string.profile_history_empty))
        } else {
            state.recentSessions.forEachIndexed { index, session ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SettingsIconTile(
                        icon = Icons.Outlined.History,
                        tint = SettingsColors.Blue,
                        container = Color(0xFF1A2D45),
                        size = 38.dp,
                        iconSize = 19.dp,
                    )
                    Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(
                            text = stringResource(Res.string.profile_history_duration, session.minutes),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = SettingsColors.Text,
                        )
                        Text(
                            text = historyDayLabel(session.daysAgo),
                            style = MaterialTheme.typography.labelSmall,
                            color = SettingsColors.TextFaint,
                        )
                    }
                }
                if (index != state.recentSessions.lastIndex) {
                    SettingsDivider(startPadding = 50.dp)
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun historyDayLabel(daysAgo: Long): String = when {
    daysAgo <= 0L -> stringResource(Res.string.profile_history_today)
    daysAgo == 1L -> stringResource(Res.string.profile_history_yesterday)
    else -> pluralStringResource(Res.plurals.profile_history_days_ago, daysAgo.toInt(), daysAgo.toInt())
}

@Composable
private fun GoalsDialog(
    state: ProfileUiState,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    NudgeySettingsDialog(
        title = stringResource(Res.string.profile_goal_title),
        onDismiss = onDismiss,
    ) {
        SettingsDialogBody(stringResource(Res.string.profile_goal_body))
        Spacer(modifier = Modifier.height(14.dp))
        listOf(2, 4, 6, 8).forEach { goal ->
            SettingsChoiceRow(
                label = pluralStringResource(Res.plurals.profile_goal_option, goal, goal),
                selected = state.dailyGoalSessions == goal,
                onClick = {
                    onSelect(goal)
                    onDismiss()
                },
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(
                Res.string.profile_goal_progress,
                state.sessionsToday,
                state.dailyGoalSessions,
            ),
            style = MaterialTheme.typography.labelSmall,
            color = SettingsColors.TextFaint,
        )
    }
}

@Composable
private fun FocusTreeDialog(
    state: ProfileUiState,
    onDismiss: () -> Unit,
) {
    val remaining = (state.treeTargetSessions - state.treeProgressSessions).coerceAtLeast(0)
    NudgeySettingsDialog(
        title = stringResource(Res.string.profile_tree_dialog_title),
        onDismiss = onDismiss,
    ) {
        Image(
            painter = painterResource(SettingsRes.drawable.profile_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().height(150.dp),
        )
        SettingsDialogBody(stringResource(Res.string.profile_tree_dialog_body))
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(
                Res.string.profile_tree_level,
                state.treeLevel,
                treeStageLabel(state.treeStage),
            ),
            style = MaterialTheme.typography.titleSmall,
            color = SettingsColors.Lime,
        )
        Text(
            text = stringResource(
                Res.string.profile_tree_dialog_progress,
                state.treeProgressSessions,
            ),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodySmall,
            color = SettingsColors.TextMuted,
        )
        Text(
            text = stringResource(
                Res.string.profile_tree_next_level,
                remaining,
                state.treeLevel + 1,
            ),
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.bodySmall,
            color = SettingsColors.TextFaint,
        )
        Spacer(modifier = Modifier.height(16.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ProfileDetailsDialog(
    state: ProfileUiState,
    name: String,
    email: String?,
    onPickAvatar: () -> Unit,
    onRemoveAvatar: () -> Unit,
    onSaveName: (String) -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
) {
    var draftName by remember(name) { mutableStateOf(state.accountName.orEmpty()) }
    var saveRequested by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onClearError() }
    LaunchedEffect(state.isSavingName, state.profileUpdateFailed, saveRequested) {
        if (saveRequested && !state.isSavingName) {
            if (state.profileUpdateFailed) {
                saveRequested = false
            } else {
                onDismiss()
            }
        }
    }

    NudgeySettingsDialog(
        title = stringResource(Res.string.profile_details_title),
        onDismiss = onDismiss,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(72.dp).clip(CircleShape)) {
                ProfileAvatarImage(
                    localPath = state.localAvatarPath,
                    photoUrl = state.accountPhotoUrl,
                    contentDescription = stringResource(Res.string.profile_photo_desc),
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(modifier = Modifier.padding(start = 14.dp).weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = SettingsColors.Text,
                )
                Text(
                    text = email ?: stringResource(Res.string.profile_no_email),
                    style = MaterialTheme.typography.bodySmall,
                    color = SettingsColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsDialogAction(
                label = stringResource(Res.string.profile_change_photo),
                onClick = onPickAvatar,
                modifier = Modifier.weight(1f),
                primary = false,
            )
            if (state.localAvatarPath != null) {
                SettingsDialogAction(
                    label = stringResource(Res.string.profile_remove_photo),
                    onClick = onRemoveAvatar,
                    modifier = Modifier.weight(1f),
                    primary = false,
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(Res.string.profile_name_label),
            style = MaterialTheme.typography.labelMedium,
            color = SettingsColors.TextMuted,
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = draftName,
            onValueChange = {
                draftName = it
                onClearError()
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !state.isSavingName,
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = SettingsColors.Text,
                unfocusedTextColor = SettingsColors.Text,
                disabledTextColor = SettingsColors.TextMuted,
                cursorColor = SettingsColors.Lime,
                focusedBorderColor = SettingsColors.Lime,
                unfocusedBorderColor = SettingsColors.BorderSoft,
                disabledBorderColor = SettingsColors.BorderSoft,
                focusedContainerColor = Color.White.copy(alpha = 0.04f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
            ),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(Res.string.profile_email_label),
            style = MaterialTheme.typography.labelMedium,
            color = SettingsColors.TextMuted,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = email ?: stringResource(Res.string.profile_no_email),
            style = MaterialTheme.typography.bodyMedium,
            color = SettingsColors.Text,
        )
        if (state.profileUpdateFailed) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.profile_update_failed),
                style = MaterialTheme.typography.bodySmall,
                color = SettingsColors.Coral,
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.profile_save),
            onClick = {
                saveRequested = true
                onSaveName(draftName)
            },
            modifier = Modifier.fillMaxWidth(),
            primary = true,
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
    }
}

@Composable
private fun focusTimeLabel(minutes: Int): String {
    val hours = minutes / 60
    val remainder = minutes % 60
    return when {
        hours == 0 -> stringResource(Res.string.profile_duration_minutes, remainder)
        remainder == 0 -> stringResource(Res.string.profile_duration_hours, hours)
        else -> stringResource(Res.string.profile_duration_hours_minutes, hours, remainder)
    }
}

@Composable
private fun treeStageLabel(stage: FocusTreeStage): String = when (stage) {
    FocusTreeStage.SEEDLING -> stringResource(Res.string.profile_tree_stage_seedling)
    FocusTreeStage.GROWING -> stringResource(Res.string.profile_tree_stage_growing)
    FocusTreeStage.FLOURISHING -> stringResource(Res.string.profile_tree_stage_flourishing)
    FocusTreeStage.BLOOMING -> stringResource(Res.string.profile_tree_stage_blooming)
    FocusTreeStage.ROOTED -> stringResource(Res.string.profile_tree_stage_rooted)
}
