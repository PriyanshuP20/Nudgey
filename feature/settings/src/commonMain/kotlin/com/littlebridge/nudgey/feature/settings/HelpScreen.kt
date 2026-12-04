package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.common.DeviceInfoProvider
import com.littlebridge.nudgey.core.common.UrlOpener
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.settings_hero_bell
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

internal enum class HelpCategory(val label: StringResource) {
    FOCUS(Res.string.help_category_focus),
    NOTIFICATIONS(Res.string.help_category_notifications),
    SYNC(Res.string.help_category_sync),
    PRIVACY(Res.string.help_category_privacy),
    DATA(Res.string.help_category_data),
    ACCOUNT(Res.string.help_category_account),
}

internal data class HelpArticle(
    val id: String,
    val category: HelpCategory,
    val title: StringResource,
    val body: StringResource,
    val keywords: String,
)

internal val helpArticles = listOf(
    HelpArticle(
        id = "focus",
        category = HelpCategory.FOCUS,
        title = Res.string.help_article_focus_title,
        body = Res.string.help_article_focus_body,
        keywords = "timer session break pause background",
    ),
    HelpArticle(
        id = "notifications",
        category = HelpCategory.NOTIFICATIONS,
        title = Res.string.help_article_notifications_title,
        body = Res.string.help_article_notifications_body,
        keywords = "permission dnd do not disturb quiet reminders",
    ),
    HelpArticle(
        id = "sync",
        category = HelpCategory.SYNC,
        title = Res.string.help_article_sync_title,
        body = Res.string.help_article_sync_body,
        keywords = "offline cloud devices sign in retry",
    ),
    HelpArticle(
        id = "privacy",
        category = HelpCategory.PRIVACY,
        title = Res.string.help_article_privacy_title,
        body = Res.string.help_article_privacy_body,
        keywords = "local data pii journal mood intentions",
    ),
    HelpArticle(
        id = "data",
        category = HelpCategory.DATA,
        title = Res.string.help_article_data_title,
        body = Res.string.help_article_data_body,
        keywords = "export import csv json delete restore backup",
    ),
    HelpArticle(
        id = "account",
        category = HelpCategory.ACCOUNT,
        title = Res.string.help_article_account_title,
        body = Res.string.help_article_account_body,
        keywords = "guest sign in sign out delete account",
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HelpScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val palette = nudgeyTheme().palette
    val urlOpener = koinInject<UrlOpener>()
    val deviceInfo = koinInject<DeviceInfoProvider>()
    var query by rememberSaveable { mutableStateOf("") }
    var category by remember { mutableStateOf<HelpCategory?>(null) }
    var selected by remember { mutableStateOf<HelpArticle?>(null) }
    var showContact by remember { mutableStateOf(false) }
    var contactError by remember { mutableStateOf(false) }
    val localized = helpArticles.map { article ->
        article to (stringResource(article.title) to stringResource(article.body))
    }
    val filtered = localized.filter { (article, copy) ->
        helpMatches(article, copy.first, copy.second, query, category)
    }

    SettingsPage(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
            SettingsHeroBackButton(
                onClick = onBack,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = NudgeySpacing.Small),
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Text(
                text = stringResource(Res.string.help_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = nudgeySemanticColors().text,
            )
            Text(
                text = stringResource(Res.string.help_subtitle),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = nudgeySemanticColors().textMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_search"),
                singleLine = true,
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                placeholder = {
                    Text(
                        text = stringResource(Res.string.help_search),
                        color = nudgeySemanticColors().textFaint,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = nudgeySemanticColors().textMuted,
                    )
                },
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
            ) {
                HelpFilterChip(
                    label = stringResource(Res.string.help_category_all),
                    selected = category == null,
                    onClick = { category = null },
                )
                HelpCategory.entries.forEach { entry ->
                    HelpFilterChip(
                        label = stringResource(entry.label),
                        selected = category == entry,
                        onClick = { category = entry },
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            if (filtered.isEmpty()) {
                NudgeyEmptyState(
                    title = stringResource(Res.string.help_empty_title),
                    body = stringResource(Res.string.help_empty_body),
                    slot = ThemeAssetSlot.RECOMMENDATION_JOURNAL,
                    fallbackArt = SettingsRes.drawable.settings_hero_bell,
                    modifier = Modifier.fillMaxWidth(),
                    compact = true,
                )
            } else {
                GlassSection {
                    filtered.forEachIndexed { index, (article, copy) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { selected = article }
                                .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium)
                                .testTag("help_article_${article.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = copy.first,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = nudgeySemanticColors().text,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = stringResource(article.category.label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nudgeySemanticColors().textMuted,
                                )
                            }
                        }
                        if (index != filtered.lastIndex) SettingsDivider()
                    }
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.35f), NudgeyRadius.PillShape)
                    .clickable(role = Role.Button) {
                        contactError = false
                        showContact = true
                    }
                    .padding(horizontal = NudgeySpacing.XLarge)
                    .testTag("help_contact"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.HelpOutline,
                    contentDescription = null,
                    tint = palette.accent,
                )
                Spacer(modifier = Modifier.padding(start = NudgeySpacing.Small))
                Text(
                    text = stringResource(Res.string.help_contact),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = nudgeySemanticColors().text,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
        }
    }

    selected?.let { article ->
        NudgeySettingsDialog(
            title = stringResource(article.title),
            onDismiss = { selected = null },
        ) {
            SettingsDialogBody(stringResource(article.body))
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_close),
                onClick = { selected = null },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showContact) {
        NudgeySettingsDialog(
            title = stringResource(Res.string.help_contact_title),
            onDismiss = { showContact = false },
        ) {
            SettingsDialogBody(stringResource(Res.string.help_contact_body))
            if (contactError) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(Res.string.error_link_open),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().coral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("help_contact_error")
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_cancel),
                onClick = { showContact = false },
                modifier = Modifier.fillMaxWidth(),
                primary = false,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            SettingsDialogAction(
                label = stringResource(Res.string.help_contact_send),
                onClick = {
                    val diagnostics = buildString {
                        appendLine("Nudgey support request")
                        appendLine("Version: ${deviceInfo.appVersionName} (${deviceInfo.appVersionCode})")
                        appendLine("Platform: ${deviceInfo.platform}")
                        appendLine("Device: ${deviceInfo.deviceModel ?: "unknown"}")
                        appendLine("Locale: ${deviceInfo.locale}")
                        appendLine()
                        appendLine("Describe the issue below:")
                    }
                    val opened = urlOpener.open(
                        AppLinks.supportMailto(
                            subject = "Nudgey support",
                            body = diagnostics,
                        ),
                    )
                    contactError = !opened
                    showContact = !opened
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HelpFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = NudgeyRadius.PillShape
    Row(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(
                if (selected) nudgeySemanticColors().lime.copy(alpha = 0.18f)
                else nudgeySemanticColors().glassSoft.copy(alpha = 0.24f),
            )
            .border(
                1.dp,
                if (selected) nudgeySemanticColors().lime.copy(alpha = 0.55f) else nudgeySemanticColors().borderSoft,
                shape,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) nudgeySemanticColors().text else nudgeySemanticColors().textMuted,
            maxLines = 1,
        )
    }
}


internal fun helpMatches(
    article: HelpArticle,
    title: String,
    body: String,
    query: String,
    category: HelpCategory?,
): Boolean {
    val categoryMatches = category == null || article.category == category
    val trimmed = query.trim()
    val queryMatches = trimmed.isBlank() ||
        title.contains(trimmed, ignoreCase = true) ||
        body.contains(trimmed, ignoreCase = true) ||
        article.keywords.contains(trimmed, ignoreCase = true)
    return categoryMatches && queryMatches
}