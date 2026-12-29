package com.littlebridge.nudgey.feature.appgate

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.ErrorState
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyGlassPulse
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainterOrNull
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val POPULAR_APP_PACKAGE_GROUPS = listOf(
    listOf("com.instagram.android", "com.instagram.lite"),
    listOf("com.google.android.youtube", "app.revanced.android.youtube"),
    listOf("com.android.chrome"),
)

@Composable
fun AppLimitsScreen(
    onBack: () -> Unit = {},
    viewModel: AppLimitsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val appsByPackage = remember(state.installedApps) {
        state.installedApps.associateBy { it.packageName }
    }
    val popularApps = remember(state.installedApps) {
        POPULAR_APP_PACKAGE_GROUPS.mapNotNull { packageNames ->
            packageNames.firstNotNullOfOrNull { packageName ->
                state.installedApps.firstOrNull { it.packageName == packageName }
            }
        }
    }
    val theme = nudgeyTheme()
    val palette = theme.palette
    val hasRules = state.rules.isNotEmpty()
    val backdropPainter = if (theme.id.isOcean && !theme.isDark) {
        null
    } else {
        themePainterOrNull(ThemeAssetSlot.UPDATE_HERO)
    }
    val haptics = rememberNudgeyHaptics()
    var editing by remember { mutableStateOf<AppLimitRule?>(null) }
    var pickerOpen by rememberSaveable { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    Box(modifier = Modifier.fillMaxSize()) {
        if (theme.id.isFire) {
            // Fire: the Emberlands gate and barrier sit behind every rule and
            // permission card. The scene is a non-interactive Canvas; the
            // existing contrast overlays stay on top so text and controls keep
            // their legibility.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("app_limits_emberlands_scene"),
            ) {
                EmberlandsScene(
                    variant = EmberlandsSceneVariant.APP_LIMITS,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else if (backdropPainter != null) {
            Image(
                painter = backdropPainter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(palette.backdropGradient)),
            )
        }
        val backdropOverlay = if (theme.isDark) {
            Brush.verticalGradient(
                listOf(
                    palette.screenOverlayTop.copy(alpha = if (hasRules) 0.72f else 0.45f),
                    palette.screenOverlayMid.copy(alpha = if (hasRules) 0.82f else 0.66f),
                    palette.screenOverlayBottom.copy(alpha = if (hasRules) 0.95f else 0.92f),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    palette.accent.copy(alpha = 0.10f),
                    Color.Transparent,
                    palette.accentSecondary.copy(alpha = 0.06f),
                ),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backdropOverlay),
        )
        if (!nudgeyTheme().id.isFire) {
            // EmberlandsScene already owns the volcanic ember field.
            NudgeyAmbientField(modifier = Modifier.matchParentSize())
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XLarge)
                .padding(top = NudgeySpacing.Small, bottom = NudgeySpacing.XXLarge),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                NudgeyIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.app_limits_cancel),
                    onClick = onBack,
                    modifier = Modifier.testTag("app_limits_back"),
                    tint = palette.textHigh,
                )
                Spacer(modifier = Modifier.weight(1f))
                NudgeyIconButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = stringResource(Res.string.app_limits_add),
                    onClick = { pickerOpen = true },
                    modifier = Modifier.testTag("app_limits_add"),
                    tint = palette.accentInk,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            if (!hasRules) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = themeMotif(Icons.Outlined.Spa, Icons.Outlined.Waves),
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = stringResource(Res.string.brand_name),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.textHigh,
                    )
                }
            }
            Text(
                text = stringResource(Res.string.app_limits_title),
                style = MaterialTheme.typography.displaySmall,
                color = palette.textHigh,
            )
            Text(
                text = stringResource(Res.string.app_limits_subtitle),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))

            if (!state.loaded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = NudgeySpacing.XXLarge),
                    contentAlignment = Alignment.Center,
                ) {
                    NudgeyCircularLoader()
                }
            } else {
            if (!state.usageAccessGranted) {
                PermissionCard(
                    icon = Icons.Outlined.Apps,
                    title = stringResource(Res.string.app_limits_permission_usage_title),
                    body = stringResource(Res.string.app_limits_permission_usage_body),
                    onClick = viewModel::openUsageAccessSettings,
                    testTag = "app_limits_usage_permission",
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
            if (!state.overlayGranted) {
                PermissionCard(
                    icon = Icons.Outlined.PictureInPictureAlt,
                    title = stringResource(Res.string.app_limits_permission_overlay_title),
                    body = stringResource(Res.string.app_limits_permission_overlay_body),
                    onClick = viewModel::openOverlaySettings,
                    testTag = "app_limits_overlay_permission",
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
            if (!state.notificationsGranted) {
                PermissionCard(
                    icon = Icons.Outlined.Notifications,
                    title = stringResource(Res.string.app_limits_permission_notifications_title),
                    body = stringResource(Res.string.app_limits_permission_notifications_body),
                    onClick = viewModel::requestNotifications,
                    testTag = "app_limits_notifications_permission",
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
            // Monitoring only means something when an intervention channel can
            // actually surface: the overlay, or the notification fallback.
            if (
                state.usageAccessGranted &&
                state.rules.any { it.enabled } &&
                (state.overlayGranted || state.notificationsGranted)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(NudgeyRadius.PillShape)
                        .background(palette.accent.copy(alpha = 0.10f))
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Timer, null, tint = palette.accentInk, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = stringResource(Res.string.app_limits_monitoring),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentInk,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }

            if (state.failed) {
                // ErrorState fills its parent; give it a bounded box inside the
                // vertically scrollable page instead of an infinite height.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                ) {
                    ErrorState(
                        message = stringResource(Res.string.app_limits_load_failed),
                        onRetry = viewModel::refresh,
                    )
                }
            } else if (state.rules.isEmpty()) {
                EmptyRules(
                    onAdd = { pickerOpen = true },
                    popularApps = popularApps,
                    onPickPopular = { app -> editing = app.toDefaultRule() },
                )
            } else {
                Text(
                    text = stringResource(Res.string.app_limits_section_limits),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (state.rules.size == 1) {
                            stringResource(Res.string.app_limits_rules_count_one)
                        } else {
                            stringResource(Res.string.app_limits_rules_count, state.rules.size)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(Res.string.app_limits_time_left, state.remainingMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentInk,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                state.rules.forEach { rule ->
                    AppLimitRuleCard(
                        rule = rule,
                        icon = appsByPackage[rule.packageName]?.icon,
                        usageMinutes = state.usageFor(rule),
                        nowEpochMillis = state.nowEpochMillis,
                        onOpen = { editing = rule },
                        onToggle = {
                            haptics.perform(NudgeyHaptic.SELECTION)
                            viewModel.setEnabled(rule.packageName, it)
                        },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(Res.string.app_limits_reset_note),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textFaint,
                    textAlign = TextAlign.Center,
                )
            }
            }
        }
    }

    if (pickerOpen) {
        val candidates = remember(state.installedApps, state.rules) {
            val ruledPackages = state.rules.mapTo(mutableSetOf()) { it.packageName }
            state.installedApps.filter { it.packageName !in ruledPackages }
        }
        AppPickerDialog(
            apps = candidates,
            onPick = { app ->
                pickerOpen = false
                editing = app.toDefaultRule()
            },
            onDismiss = { pickerOpen = false },
        )
    }

    editing?.let { rule ->
        AppLimitEditorOverlay(
            rule = rule,
            icon = appsByPackage[rule.packageName]?.icon,
            hardModeEnabled = state.hardModeEnabled,
            onSave = {
                viewModel.save(it)
                editing = null
            },
            onDelete = {
                viewModel.delete(rule.packageName)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
}

private fun InstalledApp.toDefaultRule(): AppLimitRule = AppLimitRule(
    id = packageName,
    packageName = packageName,
    appLabel = label,
    mode = AppLimitMode.NUDGE,
    dailyLimitMinutes = AppLimitRule.DEFAULT_LIMIT_MINUTES,
    createdAtEpochMillis = 0L,
)

@Composable
private fun EmptyRules(
    onAdd: () -> Unit,
    popularApps: List<InstalledApp>,
    onPickPopular: (InstalledApp) -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.XXLarge),
                tintTop = palette.glassTintTop.copy(alpha = 0.50f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.64f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.accent.copy(alpha = 0.50f),
                        palette.accent.copy(alpha = 0.16f),
                        palette.glassBorderBottom,
                    ),
                ),
                shadowRadius = 16.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(NudgeySpacing.XLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EmptyHero()
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Text(
            text = stringResource(Res.string.app_limits_empty_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.app_limits_empty_body),
            modifier = Modifier.padding(
                top = 6.dp,
                start = NudgeySpacing.Small,
                end = NudgeySpacing.Small,
            ),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        PrimaryAction(
            label = stringResource(Res.string.app_limits_add),
            onClick = onAdd,
            testTag = "app_limits_empty_add",
        )
        if (popularApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            LabeledDivider(stringResource(Res.string.app_limits_popular_title))
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    NudgeySpacing.Small,
                    Alignment.CenterHorizontally,
                ),
                verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                popularApps.forEach { app ->
                    PopularAppChip(app = app, onClick = { onPickPopular(app) })
                }
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        HowItWorksCard()
    }
}

@Composable
private fun EmptyHero() {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val art = if (theme.isDark) themePainterOrNull(ThemeAssetSlot.APP_LIMITS_HERO) else null
    // One-shot reveal; nudgeyTween snaps to the settled state for reduced motion.
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0.92f,
        animationSpec = nudgeyTween(NudgeyMotion.Emphasized, easing = NudgeyMotion.EnterEasing),
        label = "appLimitsHeroEntrance",
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .graphicsLayer {
                alpha = entrance
                val scale = 0.96f + 0.04f * entrance
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center,
    ) {
        val compact = maxWidth < 420.dp
        if (art != null) {
            Image(
                painter = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 18.dp, y = 10.dp)
                    .size(
                        width = if (compact) 165.dp else 225.dp,
                        height = if (compact) 135.dp else 175.dp,
                    )
                    .alpha(0.55f),
            )
        }
        // Reuses the shared pulse component; no new ambient loop is authored here.
        Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)) {
            NudgeyGlassPulse(size = 12.dp)
        }
        Box(
            modifier = Modifier
                .size(if (compact) 150.dp else 180.dp)
                .background(
                    Brush.radialGradient(
                        listOf(palette.accent.copy(alpha = 0.24f), Color.Transparent),
                    ),
                    CircleShape,
                ),
        )
        HeroMiniTile(
            icon = Icons.Outlined.Apps,
            size = if (compact) 42.dp else 48.dp,
            iconSize = if (compact) 19.dp else 22.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = if (compact) 14.dp else 30.dp, y = (-30).dp),
        )
        HeroMiniTile(
            icon = Icons.Outlined.NotificationsActive,
            size = if (compact) 42.dp else 48.dp,
            iconSize = if (compact) 19.dp else 22.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = if (compact) (-14).dp else (-30).dp, y = 12.dp),
        )
        Box(
            modifier = Modifier
                .size(if (compact) 108.dp else 124.dp)
                .clip(RoundedCornerShape(if (compact) 32.dp else 38.dp))
                .background(palette.accent.copy(alpha = 0.14f))
                .border(
                    1.5.dp,
                    palette.accent.copy(alpha = 0.52f),
                    RoundedCornerShape(if (compact) 32.dp else 38.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.HourglassEmpty,
                contentDescription = null,
                tint = palette.accentInk,
                modifier = Modifier.size(if (compact) 50.dp else 58.dp),
            )
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = palette.accentInk.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 10.dp)
                    .size(if (compact) 14.dp else 18.dp),
            )
        }
    }
}

@Composable
private fun HeroMiniTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.glassTintTop.copy(alpha = 0.55f))
            .border(
                1.dp,
                palette.glassBorderTop.copy(alpha = 0.35f),
                RoundedCornerShape(14.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun LabeledDivider(label: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.glassBorderTop.copy(alpha = 0.22f)),
        )
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = NudgeySpacing.Medium),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.glassBorderTop.copy(alpha = 0.22f)),
        )
    }
}

@Composable
private fun PopularAppChip(app: InstalledApp, onClick: () -> Unit) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .clip(NudgeyRadius.PillShape)
            .background(palette.glassTintTop.copy(alpha = 0.50f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.35f), NudgeyRadius.PillShape)
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 7.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
            .testTag("app_limit_popular_${app.packageName}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppBadge(
            icon = app.icon,
            label = app.label,
            size = 26.dp,
            letterStyle = MaterialTheme.typography.labelSmall,
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textHigh,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HowItWorksCard() {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.accent.copy(alpha = 0.05f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.20f), shape)
            .padding(NudgeySpacing.Medium),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.RocketLaunch,
                contentDescription = null,
                tint = palette.accentInk,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(Res.string.app_limits_how_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        BoxWithConstraints {
            if (maxWidth < 420.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium)) {
                    HowStep(
                        icon = Icons.Outlined.Apps,
                        title = stringResource(Res.string.app_limits_how_pick_title),
                        body = stringResource(Res.string.app_limits_how_pick_body),
                        horizontal = true,
                    )
                    HowStep(
                        icon = Icons.Outlined.Timer,
                        title = stringResource(Res.string.app_limits_how_limit_title),
                        body = stringResource(Res.string.app_limits_how_limit_body),
                        horizontal = true,
                    )
                    HowStep(
                        icon = Icons.Outlined.NotificationsActive,
                        title = stringResource(Res.string.app_limits_how_nudge_title),
                        body = stringResource(Res.string.app_limits_how_nudge_body),
                        horizontal = true,
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.Top) {
                    HowStep(
                        icon = Icons.Outlined.Apps,
                        title = stringResource(Res.string.app_limits_how_pick_title),
                        body = stringResource(Res.string.app_limits_how_pick_body),
                        modifier = Modifier.weight(1f),
                    )
                    StepArrow()
                    HowStep(
                        icon = Icons.Outlined.Timer,
                        title = stringResource(Res.string.app_limits_how_limit_title),
                        body = stringResource(Res.string.app_limits_how_limit_body),
                        modifier = Modifier.weight(1f),
                    )
                    StepArrow()
                    HowStep(
                        icon = Icons.Outlined.NotificationsActive,
                        title = stringResource(Res.string.app_limits_how_nudge_title),
                        body = stringResource(Res.string.app_limits_how_nudge_body),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HowStep(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    horizontal: Boolean = false,
) {
    val palette = nudgeyTheme().palette
    if (horizontal) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepIcon(icon)
            Spacer(modifier = Modifier.width(NudgeySpacing.Small + 2.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                    color = palette.textMid,
                )
            }
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StepIcon(icon)
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                textAlign = TextAlign.Center,
            )
            Text(
                text = body,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                color = palette.textMid,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StepIcon(icon: ImageVector) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(palette.accent.copy(alpha = 0.12f))
            .border(1.dp, palette.accent.copy(alpha = 0.30f), RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun StepArrow() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = nudgeyTheme().palette.textFaint,
        modifier = Modifier
            .padding(horizontal = 2.dp, vertical = 11.dp)
            .size(18.dp),
    )
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    body: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.XXLarge),
                tintTop = palette.glassTintTop.copy(alpha = 0.48f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.58f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.accent.copy(alpha = 0.34f),
                        palette.glassBorderTop.copy(alpha = 0.20f),
                        palette.glassBorderBottom,
                    ),
                ),
                shadowRadius = 12.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(NudgeySpacing.Large)
            .testTag(testTag),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(
                        1.dp,
                        palette.accent.copy(alpha = 0.34f),
                        RoundedCornerShape(13.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textHigh,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                PermissionBadge(dark = theme.isDark)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = palette.textMid,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(NudgeyRadius.PillShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(palette.accent, palette.accentSecondary),
                    ),
                )
                .nudgeyFocusRing(NudgeyRadius.PillShape)
                .clickable(role = Role.Button, onClick = onClick)
                .testTag("${testTag}_action"),
        ) {
            Text(
                text = stringResource(Res.string.app_limits_permission_action),
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.onAccent,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = palette.onAccent,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = NudgeySpacing.Medium)
                    .size(18.dp),
            )
        }
    }
}

@Composable
private fun PermissionBadge(dark: Boolean) {
    // theme-allow: the warning badge intentionally uses a fixed amber semantic.
    val background = Color(0xFFB9822F).copy(alpha = 0.20f)
    val border = Color(0xFFB9822F).copy(alpha = 0.48f)
    val ink = if (dark) Color(0xFFF3D08A) else Color(0xFF5C3B00)
    Row(
        modifier = Modifier
            .clip(NudgeyRadius.PillShape)
            .background(background)
            .border(1.dp, border, NudgeyRadius.PillShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(ink),
        )
        Text(
            text = stringResource(Res.string.app_limits_permission_badge),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
            color = ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun AppLimitRuleCard(
    rule: AppLimitRule,
    icon: ImageBitmap?,
    usageMinutes: Int,
    nowEpochMillis: Long,
    onOpen: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.62f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.58f),
                borderBrush = Brush.verticalGradient(
                    listOf(palette.glassBorderTop, palette.glassBorderBottom),
                ),
                shadowRadius = 14.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(NudgeySpacing.Large)
            .testTag("app_limit_${rule.packageName}"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppBadge(
                icon = icon,
                label = rule.appLabel,
                size = 40.dp,
                letterStyle = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rule.appLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textHigh,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        Res.string.app_limits_usage,
                        usageMinutes,
                        rule.dailyLimitMinutes,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
            }
            LimitSwitchIndicator(
                checked = rule.enabled,
                onToggle = onToggle,
                modifier = Modifier.testTag("app_limit_enabled_${rule.packageName}"),
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(palette.glassBorderBottom),
        ) {
            val targetFraction = if (rule.dailyLimitMinutes <= 0) 0f else {
                (usageMinutes.toFloat() / rule.dailyLimitMinutes).coerceIn(0f, 1f)
            }
            val fraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = nudgeyTween(NudgeyMotion.Standard),
                label = "appLimitUsageFill",
            )
            val fillColor by animateColorAsState(
                targetValue = when {
                    targetFraction >= 1f -> palette.danger
                    targetFraction >= 0.8f -> palette.accentSecondary
                    else -> palette.accent
                },
                animationSpec = nudgeyTween(NudgeyMotion.Standard),
                label = "appLimitUsageColor",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(fillColor),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(
                    if (rule.mode == AppLimitMode.PREVENT) {
                        Res.string.app_limits_mode_prevent
                    } else {
                        Res.string.app_limits_mode_nudge
                    },
                ),
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentInk,
            )
            if (rule.openPauseSeconds > 0) {
                Text(
                    text = " · ${stringResource(Res.string.app_limits_pause_label)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
            }
            if (rule.snoozeUntilEpochMillis > nowEpochMillis) {
                Text(
                    text = " · ${stringResource(Res.string.app_limits_snoozed)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentSecondary,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            val left = (rule.dailyLimitMinutes - usageMinutes).coerceAtLeast(0)
            Text(
                text = if (left == 0) {
                    stringResource(Res.string.app_limits_limit_reached)
                } else {
                    stringResource(Res.string.app_limits_time_left, left)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (left == 0) palette.danger else palette.textMid,
            )
        }
    }
}

@Composable
private fun LimitSwitchIndicator(
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Mirrors SettingsSwitchIndicator: same colour/thumb vocabulary and the same
    // toggleable Switch semantics, without importing an internal settings symbol.
    val palette = nudgeyTheme().palette
    val track by animateColorAsState(
        targetValue = if (checked) palette.accent else palette.glassTintBottom,
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "appLimitSwitchTrack",
    )
    val border by animateColorAsState(
        targetValue = if (checked) palette.accent.copy(alpha = 0.75f) else palette.glassBorderTop,
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "appLimitSwitchBorder",
    )
    val offset by animateDpAsState(
        targetValue = if (checked) 24.dp else 3.dp,
        animationSpec = nudgeyTween(NudgeyMotion.Standard),
        label = "appLimitSwitchThumb",
    )
    Box(
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(track)
            .border(1.dp, border, CircleShape)
            .nudgeyFocusRing(CircleShape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onToggle),
    ) {
        Box(
            modifier = Modifier
                .offset(x = offset, y = 3.dp)
                .size(24.dp)
                .shadow(
                    elevation = if (checked) 6.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = palette.accent.copy(alpha = 0.35f),
                    spotColor = palette.accent.copy(alpha = 0.35f),
                )
                .clip(CircleShape)
                .background(palette.textHigh),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppLimitEditorOverlay(
    rule: AppLimitRule,
    icon: ImageBitmap?,
    hardModeEnabled: Boolean,
    onSave: (AppLimitRule) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val shape = RoundedCornerShape(NudgeyRadius.XXLarge)
    var mode by remember(rule) { mutableStateOf(rule.mode) }
    var minutes by remember(rule) { mutableStateOf(rule.dailyLimitMinutes) }
    var openPause by remember(rule) { mutableStateOf(rule.openPauseSeconds > 0) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.screenOverlayBottom.copy(alpha = 0.74f))
            .clickable(role = Role.Button, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 720.dp)
                .nudgeyStaticGlass(
                    shape = shape,
                    tintTop = palette.glassTintTop.copy(alpha = 1f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 1f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.55f),
                            palette.glassBorderTop.copy(alpha = 0.25f),
                            palette.glassBorderBottom,
                        ),
                    ),
                    shadowRadius = 22.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .clip(shape)
                .pointerInput(Unit) {
                    // Keep taps inside the card from reaching the scrim and closing it.
                    detectTapGestures(onTap = {})
                },
        ) {
            EditorDecoration(theme)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(NudgeySpacing.XLarge),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            if (rule.createdAtEpochMillis == 0L) {
                                Res.string.app_limits_new_title
                            } else {
                                Res.string.app_limits_edit_title
                            },
                        ),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.textHigh,
                    )
                    NudgeyIconButton(
                        icon = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.app_limits_cancel),
                        onClick = onDismiss,
                        tint = palette.textMid,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                AppSelectorTile(icon = icon, label = rule.appLabel)
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Text(
                    text = stringResource(Res.string.app_limits_mode_section),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppLimitMode.entries
                        .filter { hardModeEnabled || it == AppLimitMode.NUDGE }
                        .forEach { option ->
                            val selected = mode == option
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(NudgeyRadius.PillShape)
                                    .background(
                                        if (selected) {
                                            palette.accent.copy(alpha = 0.12f)
                                        } else {
                                            palette.glassTintTop.copy(alpha = 0.35f)
                                        },
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) {
                                            palette.accent.copy(alpha = 0.62f)
                                        } else {
                                            palette.glassBorderTop.copy(alpha = 0.35f)
                                        },
                                        NudgeyRadius.PillShape,
                                    )
                                    .clickable(role = Role.RadioButton) { mode = option }
                                    .padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (option == AppLimitMode.PREVENT) {
                                    Icon(
                                        imageVector = Icons.Outlined.Block,
                                        contentDescription = null,
                                        tint = if (selected) palette.accentInk else palette.textMid,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        if (option == AppLimitMode.PREVENT) {
                                            Res.string.app_limits_mode_prevent
                                        } else {
                                            Res.string.app_limits_mode_nudge
                                        },
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) palette.accentInk else palette.textHigh,
                                )
                            }
                        }
                }
                Text(
                    text = stringResource(
                        if (mode == AppLimitMode.PREVENT) {
                            Res.string.app_limits_mode_prevent_desc
                        } else {
                            Res.string.app_limits_mode_nudge_desc
                        },
                    ),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.glassBorderTop.copy(alpha = 0.22f)),
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                Text(
                    text = stringResource(Res.string.app_limits_limit_label),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .clip(RoundedCornerShape(NudgeyRadius.Large))
                        .background(palette.glassTintTop.copy(alpha = 0.30f))
                        .border(
                            1.dp,
                            palette.glassBorderTop.copy(alpha = 0.32f),
                            RoundedCornerShape(NudgeyRadius.Large),
                        )
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StepperButton(
                        icon = Icons.Outlined.Remove,
                        enabled = minutes > AppLimitRule.MIN_LIMIT_MINUTES,
                        testTag = "app_limit_minus",
                        contentDescription = stringResource(Res.string.app_limits_decrease),
                        onClick = {
                            minutes = AppLimitRule.normalizeLimit(minutes - 5)
                        },
                    )
                    Text(
                        text = stringResource(Res.string.app_limits_minutes, minutes),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.textHigh,
                        textAlign = TextAlign.Center,
                    )
                    StepperButton(
                        icon = Icons.Outlined.Add,
                        enabled = minutes < AppLimitRule.MAX_LIMIT_MINUTES,
                        testTag = "app_limit_plus",
                        contentDescription = stringResource(Res.string.app_limits_increase),
                        onClick = {
                            minutes = AppLimitRule.normalizeLimit(minutes + 5)
                        },
                    )
                }
                Text(
                    text = stringResource(Res.string.app_limits_stepper_hint),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(NudgeyRadius.Large))
                        .background(palette.glassTintTop.copy(alpha = 0.28f))
                        .border(
                            1.dp,
                            palette.glassBorderTop.copy(alpha = 0.28f),
                            RoundedCornerShape(NudgeyRadius.Large),
                        )
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.app_limits_pause_label),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.textHigh,
                        )
                        Text(
                            text = stringResource(Res.string.app_limits_pause_desc),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMid,
                        )
                    }
                    LimitSwitchIndicator(
                        checked = openPause,
                        onToggle = { openPause = it },
                        modifier = Modifier.testTag("app_limit_open_pause"),
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                PrimaryAction(
                    label = stringResource(Res.string.app_limits_save),
                    onClick = {
                        onSave(
                            rule.copy(
                                mode = if (hardModeEnabled) mode else AppLimitMode.NUDGE,
                                dailyLimitMinutes = AppLimitRule.normalizeLimit(minutes),
                                openPauseSeconds = if (openPause) 5 else 0,
                                createdAtEpochMillis = if (rule.createdAtEpochMillis == 0L) {
                                    System.currentTimeMillis()
                                } else {
                                    rule.createdAtEpochMillis
                                },
                            ),
                        )
                    },
                    testTag = "app_limit_save",
                )
                if (rule.createdAtEpochMillis != 0L) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_limit_delete"),
                    ) {
                        Text(stringResource(Res.string.app_limits_delete), color = palette.danger)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.app_limits_cancel), color = palette.textMid)
                }
            }
        }
    }
}

@Composable
private fun AppSelectorTile(icon: ImageBitmap?, label: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .background(palette.glassTintTop.copy(alpha = 0.35f))
            .border(
                1.dp,
                palette.accent.copy(alpha = 0.36f),
                RoundedCornerShape(NudgeyRadius.Large),
            )
            .padding(horizontal = NudgeySpacing.Medium, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppBadge(
            icon = icon,
            label = label,
            size = 48.dp,
            letterStyle = MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(Res.string.app_limits_pick_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    enabled: Boolean,
    testTag: String,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (enabled) palette.accent.copy(alpha = 0.12f) else Color.Transparent,
            )
            .border(
                1.dp,
                if (enabled) {
                    palette.accent.copy(alpha = 0.38f)
                } else {
                    palette.glassBorderTop.copy(alpha = 0.18f)
                },
                CircleShape,
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) palette.accentInk else palette.textFaint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun BoxScope.EditorDecoration(theme: com.littlebridge.nudgey.core.designsystem.theme.NudgeyThemeBundle) {
    val palette = theme.palette
    val hero = themePainterOrNull(ThemeAssetSlot.APP_LIMITS_HERO)
    if (theme.id.isForest && hero != null) {
        Image(
            painter = hero,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 26.dp, y = (-26).dp)
                .size(width = 132.dp, height = 104.dp)
                .alpha(0.34f),
        )
        Image(
            painter = hero,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 20.dp, y = 20.dp)
                .size(width = 96.dp, height = 76.dp)
                .alpha(0.24f),
        )
    } else if (theme.id.isOcean) {
        EditorBubbles(palette.accent)
    }
}

@Composable
private fun BoxScope.EditorBubbles(accent: Color) {
    Box(modifier = Modifier.matchParentSize()) {
        EditorBubble(58.dp, accent, Modifier.align(Alignment.TopEnd).offset(x = (-54).dp, y = 54.dp))
        EditorBubble(30.dp, accent, Modifier.align(Alignment.TopEnd).offset(x = (-22).dp, y = 26.dp))
        EditorBubble(22.dp, accent, Modifier.align(Alignment.TopEnd).offset(x = (-94).dp, y = 18.dp))
        EditorBubble(46.dp, accent, Modifier.align(Alignment.BottomEnd).offset(x = (-30).dp, y = (-80).dp))
        EditorBubble(18.dp, accent, Modifier.align(Alignment.BottomEnd).offset(x = (-86).dp, y = (-46).dp))
    }
}

@Composable
private fun EditorBubble(size: Dp, accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .border(
                1.dp,
                accent.copy(alpha = 0.10f),
                CircleShape,
            )
            .background(accent.copy(alpha = 0.02f), CircleShape),
    )
}

@Composable
private fun AppPickerDialog(
    apps: List<InstalledApp>,
    onPick: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(apps, query) {
        apps.filter {
            query.isBlank() || it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }
    NudgeyGlassDialog(
        title = stringResource(Res.string.app_limits_pick_title),
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.app_limits_cancel),
        closeIcon = Icons.Outlined.Close,
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().testTag("app_limit_search"),
            singleLine = true,
            leadingIcon = {
                Icon(Icons.Outlined.Search, null, tint = palette.textMid)
            },
            placeholder = {
                Text(
                    text = stringResource(Res.string.app_limits_pick_search),
                    color = palette.textFaint,
                )
            },
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        if (filtered.isEmpty()) {
            Text(
                text = stringResource(Res.string.app_limits_pick_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(filtered, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(NudgeyRadius.Medium))
                            .clickable(role = Role.Button) { onPick(app) }
                            .padding(vertical = 10.dp, horizontal = NudgeySpacing.Small)
                            .testTag("app_limit_pick_${app.packageName}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppBadge(
                            icon = app.icon,
                            label = app.label,
                            size = 32.dp,
                            letterStyle = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textHigh,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppBadge(
    icon: ImageBitmap?,
    label: String,
    size: Dp,
    letterStyle: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                style = letterStyle.copy(fontWeight = FontWeight.Bold),
                color = palette.accentInk,
            )
        }
    }
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit, testTag: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(NudgeyRadius.PillShape)
            .background(Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)))
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
    }
}
