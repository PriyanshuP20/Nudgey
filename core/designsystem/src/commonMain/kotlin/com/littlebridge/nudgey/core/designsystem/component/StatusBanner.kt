package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The severity/state carried by a [NudgeyStatusBanner]. */
enum class NudgeyStatusKind {
    OFFLINE,
    DEGRADED,
    MAINTENANCE,
    SYNC,
    ERROR,
}

/**
 * App-wide connection/sync health provided by the shell. Screens read this to
 * render the same offline/degraded/sync banner without duplicating state.
 */
data class NudgeyAppHealth(
    val offline: Boolean = false,
    val syncError: Boolean = false,
    val pendingOperations: Int = 0,
    val retrying: Boolean = false,
    val onRetry: () -> Unit = {},
) {
    /**
     * One banner at a time, highest impact first: offline beats a sync delay.
     * A soft "updates are delayed" state deliberately raises no banner — a
     * single hiccup in a background refresh must not take over the UI; the
     * app silently retries and cached content stays usable.
     */
    val kind: NudgeyStatusKind?
        get() = when {
            offline -> NudgeyStatusKind.OFFLINE
            syncError -> NudgeyStatusKind.SYNC
            else -> null
        }
}

val LocalNudgeyAppHealth = staticCompositionLocalOf { NudgeyAppHealth() }

/**
 * Shell health banner. Renders nothing when the app has no connection or sync
 * problem, so screens can place it unconditionally.
 */
@Composable
fun NudgeyGlobalStatusBanner(
    modifier: Modifier = Modifier,
    health: NudgeyAppHealth = LocalNudgeyAppHealth.current,
) {
    val kind = health.kind ?: return
    NudgeyStatusBanner(
        kind = kind,
        modifier = modifier,
        onAction = health.onRetry,
        isRetrying = health.retrying,
    )
}

/**
 * One banner for offline, degraded backend, maintenance, sync, and load errors.
 *
 * - severity is carried by icon + accent, while body text stays on the theme's
 *   high-contrast text ramp;
 * - a polite live region announces the title and message together when the
 *   banner appears;
 * - retry is disabled while [isRetrying] so a burst of taps cannot fan out;
 * - details expand in place for users who want the full explanation.
 */
@Composable
fun NudgeyStatusBanner(
    kind: NudgeyStatusKind,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    details: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    isRetrying: Boolean = false,
) {
    val palette = nudgeyTheme().palette
    val titleText = title ?: stringResource(kind.defaultTitle())
    val messageText = message ?: stringResource(kind.defaultMessage())
    val detailsText = details ?: stringResource(kind.defaultDetails())
    val actionText = actionLabel ?: stringResource(Res.string.retry)
    val accent = if (kind == NudgeyStatusKind.ERROR) palette.danger else palette.accentInk
    val onAccent = if (kind == NudgeyStatusKind.ERROR) palette.onDanger else palette.onAccent
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    var expanded by rememberSaveable(kind) { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("status_banner")
            .nudgeyStaticGlass(
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.97f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.97f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.48f),
                        palette.glassBorderBottom.copy(alpha = 0.22f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = kind.icon(),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titleText,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                    // Keep one live node: announcing the message separately would
                    // speak the banner twice. TalkBack reads this label instead of
                    // the title alone, so both strings arrive in one announcement.
                    contentDescription = "$titleText. $messageText"
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
            Text(
                text = messageText,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(nudgeyTween()),
                exit = fadeOut(nudgeyTween()),
            ) {
                Text(
                    text = detailsText,
                    modifier = Modifier
                        .padding(top = NudgeySpacing.XSmall)
                        .testTag("status_banner_details_text"),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
            }
            Row(
                modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onAction != null) {
                    StatusAction(
                        label = actionText,
                        accent = accent,
                        contentColor = onAccent,
                        isRetrying = isRetrying,
                        onClick = onAction,
                    )
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("status_banner_details"),
                ) {
                    Text(
                        text = stringResource(
                            if (expanded) Res.string.status_hide_details else Res.string.status_details,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textMid,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusAction(
    label: String,
    accent: Color,
    contentColor: Color,
    isRetrying: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = if (isRetrying) 0.55f else 1f))
            .nudgeyFocusRing(CircleShape)
            .clickable(enabled = !isRetrying, role = Role.Button, onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 8.dp)
            .testTag("status_banner_action"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isRetrying) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = contentColor,
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp),
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
        )
    }
}

private fun NudgeyStatusKind.icon(): ImageVector = when (this) {
    NudgeyStatusKind.OFFLINE -> Icons.Outlined.CloudOff
    NudgeyStatusKind.DEGRADED -> Icons.Outlined.Cloud
    NudgeyStatusKind.MAINTENANCE -> Icons.Outlined.Build
    NudgeyStatusKind.SYNC -> Icons.Outlined.Sync
    NudgeyStatusKind.ERROR -> Icons.Outlined.ErrorOutline
}

private fun NudgeyStatusKind.defaultTitle(): StringResource = when (this) {
    NudgeyStatusKind.OFFLINE -> Res.string.status_offline_title
    NudgeyStatusKind.DEGRADED -> Res.string.status_degraded_title
    NudgeyStatusKind.MAINTENANCE -> Res.string.status_maintenance_title
    NudgeyStatusKind.SYNC -> Res.string.status_sync_title
    NudgeyStatusKind.ERROR -> Res.string.status_error_title
}

private fun NudgeyStatusKind.defaultMessage(): StringResource = when (this) {
    NudgeyStatusKind.OFFLINE -> Res.string.status_offline_body
    NudgeyStatusKind.DEGRADED -> Res.string.status_degraded_body
    NudgeyStatusKind.MAINTENANCE -> Res.string.status_maintenance_body
    NudgeyStatusKind.SYNC -> Res.string.status_sync_body
    NudgeyStatusKind.ERROR -> Res.string.status_error_body
}

private fun NudgeyStatusKind.defaultDetails(): StringResource = when (this) {
    NudgeyStatusKind.OFFLINE -> Res.string.status_offline_details
    NudgeyStatusKind.DEGRADED -> Res.string.status_degraded_details
    NudgeyStatusKind.MAINTENANCE -> Res.string.status_maintenance_details
    NudgeyStatusKind.SYNC -> Res.string.status_sync_details
    NudgeyStatusKind.ERROR -> Res.string.status_error_details
}
