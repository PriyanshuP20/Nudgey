package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStateEntrance
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainterOrNull
import com.littlebridge.nudgey.core.common.validation.ValidationError
import com.littlebridge.nudgey.core.common.validation.ValidationResult
import com.littlebridge.nudgey.core.common.validation.validateDisplayName
import com.littlebridge.nudgey.core.domain.profile.OceanCompanion
import com.littlebridge.nudgey.core.domain.profile.companionIsThriving
import com.littlebridge.nudgey.core.domain.profile.companionLiftDp
import com.littlebridge.nudgey.localization.*
import kotlin.math.roundToInt
import kotlin.math.sin
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeyRingWeight
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    onBack: () -> Unit = {},
    onSettingsClick: (() -> Unit)? = null,
    onPickAvatar: () -> Unit = {},
    onOpenJournal: () -> Unit = {},
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDetails by remember { mutableStateOf(false) }
    val accountName = state.accountName?.takeIf { it.isNotBlank() }
        ?: state.accountEmail?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: stringResource(Res.string.profile_guest_name)
    val accountEmail = state.accountEmail?.takeIf { it.isNotBlank() }
    val loginMode = loginModeLabel(state.providerIds, state.isGuest)

    SettingsPage(modifier = modifier) {
        ProfileHero(
            name = accountName,
            email = accountEmail,
            loginMode = loginMode,
            localAvatarPath = state.localAvatarPath,
            photoUrl = state.accountPhotoUrl,
            onBack = onBack,
            onSettings = onSettingsClick,
        )
        if (LocalWideContent.current) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NudgeySpacing.XLarge)
                    .testTag("profile_wide"),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
            ) {
                ProfileSummary(
                    state = state,
                    bottomPadding = bottomContentPadding,
                    onEdit = { showDetails = true },
                    onSelectCompanion = viewModel::selectCompanion,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_summary_column"),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_history_column"),
                ) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    ProfileHistoryCard(
                        sessions = state.recentSessions,
                        onViewAll = onOpenJournal,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge + bottomContentPadding))
                }
            }
        } else {
            Column {
                ProfileSummary(
                    state = state,
                    bottomPadding = 0.dp,
                    onEdit = { showDetails = true },
                    onSelectCompanion = viewModel::selectCompanion,
                    modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge),
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ProfileHistoryCard(
                    sessions = state.recentSessions,
                    onViewAll = onOpenJournal,
                    modifier = Modifier
                        .padding(horizontal = NudgeySpacing.XLarge)
                        .testTag("profile_history_phone"),
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge + bottomContentPadding))
            }
        }
    }

    if (showDetails) {
        ProfileDetailsDialog(
            state = state,
            name = accountName,
            email = accountEmail,
            loginMode = loginMode,
            onPickAvatar = onPickAvatar,
            onRemoveAvatar = viewModel::removeAvatar,
            onSaveName = viewModel::updateDisplayName,
            onClearError = viewModel::clearProfileError,
            onDismiss = { showDetails = false },
        )
    }
}

@Composable
private fun ProfileSummary(
    state: ProfileUiState,
    bottomPadding: Dp,
    onEdit: () -> Unit,
    onSelectCompanion: (OceanCompanion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(modifier = modifier) {
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        ProfileStatsCard(state)
        if (nudgeyTheme().id.isOcean) {
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            TideCompanionCard(
                selected = state.companion,
                streakDays = state.currentStreak,
                onSelect = onSelectCompanion,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        GlassSection {
            SettingsRow(
                title = stringResource(Res.string.profile_edit_row),
                subtitle = stringResource(Res.string.profile_edit_row_desc),
                onClick = onEdit,
                leading = {
                    SettingsIconTile(
                        icon = Icons.Outlined.PersonOutline,
                        tint = nudgeySemanticColors().lime,
                        container = palette.accent.copy(alpha = 0.14f),
                    )
                },
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge + bottomPadding))
    }
}

@Composable
private fun ProfileHistoryCard(
    sessions: List<ProfileHistoryItem>,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSection(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.Large)
                .testTag("profile_history_card"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SettingsIconTile(
                    icon = Icons.Outlined.History,
                    tint = nudgeySemanticColors().blue,
                    container = nudgeySemanticColors().blue.copy(alpha = 0.14f),
                )
                Column(modifier = Modifier.padding(start = NudgeySpacing.Medium).weight(1f)) {
                    Text(
                        text = stringResource(Res.string.profile_history),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = nudgeySemanticColors().text,
                    )
                    Text(
                        text = stringResource(Res.string.profile_history_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = nudgeySemanticColors().textMuted,
                    )
                }
                TextButton(
                    onClick = onViewAll,
                    modifier = Modifier.testTag("profile_journal_view_all"),
                ) {
                    Text(
                        text = stringResource(Res.string.journal_view_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = nudgeySemanticColors().lime,
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            if (sessions.isEmpty()) {
                Text(
                    text = stringResource(Res.string.profile_history_empty),
                    modifier = Modifier.nudgeyStateEntrance(),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().textMuted,
                )
            } else {
                sessions.forEachIndexed { index, session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .testTag("profile_history_row"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = nudgeySemanticColors().blue,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.padding(start = 10.dp).weight(1f)) {
                            Text(
                                text = stringResource(
                                    Res.string.profile_history_duration,
                                    session.minutes,
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = nudgeySemanticColors().text,
                            )
                            Text(
                                text = historyDayLabel(session.daysAgo),
                                style = MaterialTheme.typography.labelSmall,
                                color = nudgeySemanticColors().textFaint,
                            )
                        }
                    }
                    if (index != sessions.lastIndex) {
                        SettingsDivider(startPadding = 28.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun historyDayLabel(daysAgo: Long): String = when {
    daysAgo <= 0L -> stringResource(Res.string.profile_history_today)
    daysAgo == 1L -> stringResource(Res.string.profile_history_yesterday)
    else -> pluralStringResource(
        Res.plurals.profile_history_days_ago,
        daysAgo.toInt(),
        daysAgo.toInt(),
    )
}

@Composable
private fun loginModeLabel(providerIds: List<String>, isGuest: Boolean): String = when {
    isGuest -> stringResource(Res.string.profile_login_guest)
    "google.com" in providerIds && "password" in providerIds -> stringResource(Res.string.profile_login_linked)
    "google.com" in providerIds -> stringResource(Res.string.profile_login_google)
    "password" in providerIds -> stringResource(Res.string.profile_login_email)
    "on_device" in providerIds -> stringResource(Res.string.profile_login_on_device)
    else -> stringResource(Res.string.profile_login_account)
}

@Composable
private fun ProfileHero(
    name: String,
    email: String?,
    loginMode: String,
    localAvatarPath: String?,
    photoUrl: String?,
    onBack: () -> Unit,
    onSettings: (() -> Unit)?,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(344.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = NudgeySpacing.XLarge)
                .size(240.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            nudgeySemanticColors().lime.copy(alpha = 0.20f),
                            nudgeySemanticColors().green.copy(alpha = 0.05f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        themePainterOrNull(ThemeAssetSlot.PROFILE_SAPLING)?.let { painter ->
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 100.dp, end = 10.dp)
                    .size(NudgeyArtSize.Compact),
            )
        }
        SettingsHeroBackButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = NudgeySpacing.XLarge, top = 10.dp)
                .align(Alignment.TopStart),
        )
        if (onSettings != null) {
            ProfileHeroSettingsButton(
                onClick = onSettings,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(end = NudgeySpacing.XLarge, top = 10.dp)
                    .align(Alignment.TopEnd),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 50.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.size(124.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = 24.dp,
                            shape = CircleShape,
                            ambientColor = nudgeySemanticColors().lime.copy(alpha = 0.35f),
                            spotColor = nudgeySemanticColors().lime.copy(alpha = 0.3f),
                        )
                        .clip(CircleShape)
                        .background(nudgeySemanticColors().lime.copy(alpha = 0.10f))
                        .border(
                            width = NudgeyRingWeight.Standard,
                            brush = Brush.linearGradient(
                                listOf(nudgeySemanticColors().lime, nudgeySemanticColors().teal.copy(alpha = 0.55f)),
                            ),
                            shape = CircleShape,
                        )
                        .padding(NudgeySpacing.XSmall)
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
                                    palette.textHigh.copy(alpha = 0.38f),
                                    palette.accent.copy(alpha = 0.28f),
                                ),
                            ),
                            shadowRadius = 0.dp,
                            sheenAlpha = palette.glassSheen.alpha,
                        ),
                )
            }
            Text(
                text = name,
                modifier = Modifier.padding(top = NudgeySpacing.Medium),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 31.sp,
                ),
                color = nudgeySemanticColors().text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = email ?: stringResource(Res.string.profile_no_email),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = nudgeySemanticColors().textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(10.dp))
            LoginModePill(loginMode)
        }
    }
}

@Composable
private fun LoginModePill(label: String) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(nudgeySemanticColors().lime.copy(alpha = 0.10f))
            .border(1.dp, nudgeySemanticColors().lime.copy(alpha = 0.30f), CircleShape)
            .padding(horizontal = NudgeySpacing.Medium, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = nudgeySemanticColors().lime,
            modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = nudgeySemanticColors().textMuted,
        )
    }
}

@Composable
private fun TideCompanionCard(
    selected: OceanCompanion,
    streakDays: Int,
    onSelect: (OceanCompanion) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val transition = rememberInfiniteTransition(label = "companionBob")
    // Keep the phase as State so the sine/lift math runs in graphicsLayer only.
    val phase = if (!reduceMotion) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Profile,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "companionPhase",
        )
    } else {
        null
    }
    val liftPx = with(LocalDensity.current) {
        companionLiftDp(streakDays).dp.toPx()
    }
    GlassSection {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.Large)
                .testTag("profile_companion"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.profile_companion_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = nudgeySemanticColors().text,
            )
            Text(
                text = stringResource(Res.string.profile_companion_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = nudgeySemanticColors().textMuted,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .graphicsLayer {
                        translationY = if (phase == null) {
                            0f
                        } else {
                            sin(phase.value * 6.2832f) * liftPx
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.20f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                CompanionImage(
                    companion = selected,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, palette.accent.copy(alpha = 0.55f), CircleShape),
                )
            }
            Text(
                text = if (companionIsThriving(streakDays)) {
                    stringResource(Res.string.profile_companion_thriving, streakDays)
                } else {
                    stringResource(Res.string.profile_companion_growing)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_companion_streak"),
                style = MaterialTheme.typography.labelSmall,
                color = nudgeySemanticColors().lime,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                OceanCompanion.entries.forEach { companion ->
                    CompanionChoice(
                        companion = companion,
                        selected = companion == selected,
                        onSelect = onSelect,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanionImage(
    companion: OceanCompanion,
    modifier: Modifier = Modifier,
) {
    val slot = when (companion) {
        OceanCompanion.JELLYFISH -> ThemeAssetSlot.GARDEN_JELLYFISH
        OceanCompanion.MANTA -> ThemeAssetSlot.GARDEN_MANTA
        OceanCompanion.TURTLE -> ThemeAssetSlot.GARDEN_TURTLE
    }
    themePainterOrNull(slot)?.let { painter ->
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier,
        )
    }
}

@Composable
private fun CompanionChoice(
    companion: OceanCompanion,
    selected: Boolean,
    onSelect: (OceanCompanion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val label = when (companion) {
        OceanCompanion.JELLYFISH -> stringResource(Res.string.profile_companion_jellyfish)
        OceanCompanion.MANTA -> stringResource(Res.string.profile_companion_manta)
        OceanCompanion.TURTLE -> stringResource(Res.string.profile_companion_turtle)
    }
    val tag = when (companion) {
        OceanCompanion.JELLYFISH -> "profile_companion_jellyfish"
        OceanCompanion.MANTA -> "profile_companion_manta"
        OceanCompanion.TURTLE -> "profile_companion_turtle"
    }
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val background by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = settingsSelectionSpec(),
        label = "companionSelectionBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = settingsSelectionSpec(),
        label = "companionSelectionBorder",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) nudgeySemanticColors().lime else nudgeySemanticColors().textMuted,
        animationSpec = settingsSelectionSpec(),
        label = "companionSelectionLabel",
    )
    Column(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = { onSelect(companion) },
            )
            .padding(vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompanionImage(
            companion = companion,
            modifier = Modifier.size(54.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            maxLines = 1,
        )
    }
}

/** The last frame always lands on the exact target, never a rounded estimate. */
internal fun profileCountUpValue(target: Int, progress: Float): Int {
    val safeTarget = target.coerceAtLeast(0)
    return if (safeTarget == 0 || progress >= 1f) {
        safeTarget
    } else {
        (safeTarget * progress.coerceIn(0f, 1f)).roundToInt()
    }
}

/** Small, capped stagger for the four stat reveals. */
internal fun profileStaggerDelay(index: Int): Int =
    (index.coerceAtLeast(0) * 45).coerceAtMost(180)

@Composable
private fun countUpStat(target: Int, delayMillis: Int, enabled: Boolean): Int {
    val progress = remember(target, enabled) {
        Animatable(if (enabled) 0f else 1f)
    }
    LaunchedEffect(progress, target, enabled) {
        if (!enabled) return@LaunchedEffect
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = NudgeyMotion.Emphasized,
                delayMillis = delayMillis,
                easing = NudgeyMotion.StandardEasing,
            ),
        )
    }
    return profileCountUpValue(target, progress.value)
}

@Composable
private fun ProfileStatsCard(state: ProfileUiState) {
    val animate = !rememberReduceMotion() && !LocalNudgeyLowRam.current
    val statsKey = "${state.totalSessions}-${state.totalMinutes}-${state.currentStreak}-${state.bestStreak}"
    val sessions = countUpStat(state.totalSessions, profileStaggerDelay(0), animate)
    val minutes = countUpStat(state.totalMinutes, profileStaggerDelay(1), animate)
    val streak = countUpStat(state.currentStreak, profileStaggerDelay(2), animate)
    val bestStreak = countUpStat(state.bestStreak, profileStaggerDelay(3), animate)
    GlassSection {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = NudgeySpacing.Large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileStat(
                icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
                tint = nudgeySemanticColors().lime,
                value = sessions.toString(),
                finalValue = state.totalSessions.toString(),
                label = stringResource(Res.string.profile_stat_sessions),
                modifier = Modifier.weight(1f),
                entranceKey = statsKey,
                entranceDelayMillis = profileStaggerDelay(0),
            )
            StatDivider()
            ProfileStat(
                icon = Icons.Outlined.BarChart,
                tint = nudgeySemanticColors().teal,
                value = focusTimeLabel(minutes),
                finalValue = focusTimeLabel(state.totalMinutes),
                label = stringResource(Res.string.profile_stat_focus_time),
                modifier = Modifier.weight(1f),
                entranceKey = statsKey,
                entranceDelayMillis = profileStaggerDelay(1),
            )
            StatDivider()
            ProfileStat(
                icon = Icons.Outlined.LocalFireDepartment,
                tint = nudgeySemanticColors().coral,
                value = streak.toString(),
                finalValue = state.currentStreak.toString(),
                label = stringResource(Res.string.profile_stat_day_streak),
                modifier = Modifier.weight(1f),
                entranceKey = statsKey,
                entranceDelayMillis = profileStaggerDelay(2),
            )
            StatDivider()
            ProfileStat(
                icon = Icons.Outlined.EmojiEvents,
                tint = nudgeySemanticColors().gold,
                value = bestStreak.toString(),
                finalValue = state.bestStreak.toString(),
                label = stringResource(Res.string.profile_stat_best_streak),
                modifier = Modifier.weight(1f),
                entranceKey = statsKey,
                entranceDelayMillis = profileStaggerDelay(3),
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
    finalValue: String = value,
    entranceKey: Any? = null,
    entranceDelayMillis: Int = 0,
) {
    Column(
        modifier = modifier.padding(horizontal = NudgeySpacing.XSmall),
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
            modifier = Modifier
                .padding(top = NudgeySpacing.XSmall)
                .nudgeyStateEntrance(key = entranceKey, delayMillis = entranceDelayMillis)
                // TalkBack reads the final number, never a mid-count frame.
                .clearAndSetSemantics { contentDescription = finalValue },
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 22.sp,
            ),
            color = nudgeySemanticColors().text,
            maxLines = 1,
        )
        Text(
            text = label,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
            color = nudgeySemanticColors().textMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun StatDivider() {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(48.dp)
            .background(palette.glassBorderBottom),
    )
}

@Composable
private fun ProfileDetailsDialog(
    state: ProfileUiState,
    name: String,
    email: String?,
    loginMode: String,
    onPickAvatar: () -> Unit,
    onRemoveAvatar: () -> Unit,
    onSaveName: (String) -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
) {
    var draftName by remember(name) { mutableStateOf(state.accountName.orEmpty()) }
    var saveRequested by remember { mutableStateOf(false) }
    val trimmedName = draftName.trim()
    val nameError = when ((validateDisplayName(draftName) as? ValidationResult.Invalid)?.error) {
        ValidationError.BLANK -> stringResource(Res.string.profile_name_blank)
        ValidationError.TOO_LONG -> stringResource(Res.string.profile_name_too_long)
        else -> null
    }
    val nameCount = stringResource(Res.string.profile_name_count, draftName.length, 80)
    val palette = nudgeyTheme().palette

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
            Column(modifier = Modifier.padding(start = NudgeySpacing.Large).weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = nudgeySemanticColors().text,
                )
                Text(
                    text = email ?: stringResource(Res.string.profile_no_email),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = loginMode,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = nudgeySemanticColors().lime,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Row {
            SettingsDialogAction(
                label = stringResource(Res.string.profile_change_photo),
                onClick = onPickAvatar,
                modifier = Modifier.weight(1f),
                primary = false,
            )
            if (state.localAvatarPath != null) {
                Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                SettingsDialogAction(
                    label = stringResource(Res.string.profile_remove_photo),
                    onClick = onRemoveAvatar,
                    modifier = Modifier.weight(1f),
                    primary = false,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        Text(
            text = stringResource(Res.string.profile_name_label),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textMuted,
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
            isError = nameError != null,
            supportingText = {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = nameError.orEmpty(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (nameError != null) nudgeySemanticColors().coral else nudgeySemanticColors().textMuted,
                    )
                    Text(
                        text = nameCount,
                        style = MaterialTheme.typography.labelSmall,
                        color = nudgeySemanticColors().textMuted,
                    )
                }
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = nudgeySemanticColors().text,
                unfocusedTextColor = nudgeySemanticColors().text,
                disabledTextColor = nudgeySemanticColors().textMuted,
                cursorColor = nudgeySemanticColors().lime,
                focusedBorderColor = nudgeySemanticColors().lime,
                unfocusedBorderColor = nudgeySemanticColors().borderSoft,
                disabledBorderColor = nudgeySemanticColors().borderSoft,
                focusedContainerColor = palette.glassBorderTop.copy(alpha = 0.04f),
                unfocusedContainerColor = palette.glassBorderTop.copy(alpha = 0.04f),
            ),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Text(
            text = stringResource(Res.string.profile_email_label),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textMuted,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        Text(
            text = email ?: stringResource(Res.string.profile_no_email),
            style = MaterialTheme.typography.bodyMedium,
            color = nudgeySemanticColors().text,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Text(
            text = stringResource(Res.string.profile_login_label),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textMuted,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        Text(
            text = loginMode,
            style = MaterialTheme.typography.bodyMedium,
            color = nudgeySemanticColors().text,
        )
        if (state.profileUpdateFailed) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.profile_update_failed),
                style = MaterialTheme.typography.bodySmall,
                color = nudgeySemanticColors().coral,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        SettingsDialogAction(
            label = stringResource(Res.string.profile_save),
            onClick = {
                if (nameError == null) {
                    saveRequested = true
                    onSaveName(trimmedName)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            primary = true,
            enabled = nameError == null && !state.isSavingName,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        SettingsDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            primary = false,
        )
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
            .background(nudgeySemanticColors().glassSoft)
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .testTag("profile_settings")
            .then(surfaceModifier)
            .clip(CircleShape)
            .border(1.dp, nudgeySemanticColors().borderSoft, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = null,
            tint = nudgeySemanticColors().text,
            modifier = Modifier.size(21.dp),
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