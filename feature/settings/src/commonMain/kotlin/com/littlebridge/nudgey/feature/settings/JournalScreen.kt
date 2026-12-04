package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStateEntrance
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeySkeletonList
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.feature.settings.resources.Res as SettingsRes
import com.littlebridge.nudgey.feature.settings.resources.settings_hero_bell
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

private const val JournalSkeletonCards = 3

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: JournalViewModel = koinViewModel(),
) {
    val entries by viewModel.filtered.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val tags by viewModel.tags.collectAsStateWithLifecycle()
    val palette = nudgeyTheme().palette
    var selected by remember { mutableStateOf<FocusJournalEntry?>(null) }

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
                text = stringResource(Res.string.journal_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = nudgeySemanticColors().text,
            )
            Text(
                text = stringResource(Res.string.journal_subtitle),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = nudgeySemanticColors().textMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            OutlinedTextField(
                value = filters.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("journal_search"),
                singleLine = true,
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                placeholder = {
                    Text(
                        text = stringResource(Res.string.journal_search),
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
            JournalFilterRow(label = stringResource(Res.string.journal_date_label)) {
                    JournalFilterChip(
                        label = stringResource(Res.string.journal_filter_all),
                        selected = filters.date == JournalDateFilter.ANY,
                        onClick = { viewModel.setDate(JournalDateFilter.ANY) },
                    )
                    JournalFilterChip(
                        label = stringResource(Res.string.journal_filter_week),
                        selected = filters.date == JournalDateFilter.LAST_7_DAYS,
                        onClick = { viewModel.setDate(JournalDateFilter.LAST_7_DAYS) },
                    )
                    JournalFilterChip(
                        label = stringResource(Res.string.journal_filter_month),
                        selected = filters.date == JournalDateFilter.LAST_30_DAYS,
                        onClick = { viewModel.setDate(JournalDateFilter.LAST_30_DAYS) },
                    )
                }
                JournalFilterRow(label = stringResource(Res.string.journal_duration_label)) {
                    JournalFilterChip(
                        label = stringResource(Res.string.journal_filter_all),
                        selected = filters.duration == JournalDurationFilter.ANY,
                        onClick = { viewModel.setDuration(JournalDurationFilter.ANY) },
                    )
                    JournalFilterChip(
                        label = stringResource(Res.string.journal_filter_short),
                        selected = filters.duration == JournalDurationFilter.SHORT,
                        onClick = { viewModel.setDuration(JournalDurationFilter.SHORT) },
                    )
                    JournalFilterChip(
                        label = stringResource(Res.string.journal_filter_long),
                        selected = filters.duration == JournalDurationFilter.LONG,
                        onClick = { viewModel.setDuration(JournalDurationFilter.LONG) },
                    )
                }
                JournalFilterRow(label = stringResource(Res.string.journal_mood_label)) {
                    JournalFilterChip(
                        label = stringResource(Res.string.journal_mood_any),
                        selected = filters.mood == null,
                        onClick = { viewModel.setMood(null) },
                    )
                    FocusReflectionMood.entries.forEach { mood ->
                        JournalFilterChip(
                            label = moodLabel(mood),
                            selected = filters.mood == mood,
                            onClick = { viewModel.setMood(mood) },
                        )
                    }
                }
                if (tags.isNotEmpty()) {
                    JournalFilterRow(label = stringResource(Res.string.journal_tag_label)) {
                        JournalFilterChip(
                            label = stringResource(Res.string.journal_tag_any),
                            selected = filters.tag == null,
                            onClick = { viewModel.setTag(null) },
                        )
                        tags.forEach { tag ->
                            JournalFilterChip(
                                label = tagLabel(tag),
                                selected = filters.tag == tag,
                                onClick = { viewModel.setTag(tag) },
                            )
                        }
                    }
                }
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Text(
                text = stringResource(Res.string.journal_count, entries.size),
                style = MaterialTheme.typography.labelMedium,
                color = nudgeySemanticColors().textMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            if (isLoading) {
                NudgeySkeletonList(
                    count = JournalSkeletonCards,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = NudgeySpacing.XXLarge)
                        .testTag("journal_loading"),
                )
            } else if (entries.isEmpty()) {
                // An empty filtered result is not an empty journal; offer a way back.
                val filteredOut = filters.hasActiveFilters()
                NudgeyEmptyState(
                    title = stringResource(
                        if (filteredOut) Res.string.activity_empty_filter_title
                        else Res.string.journal_empty_title,
                    ),
                    body = stringResource(
                        if (filteredOut) Res.string.activity_empty_filter_body
                        else Res.string.journal_empty_body,
                    ),
                    slot = ThemeAssetSlot.RECOMMENDATION_JOURNAL,
                    fallbackArt = SettingsRes.drawable.settings_hero_bell,
                    modifier = Modifier.fillMaxWidth().nudgeyStateEntrance(),
                    compact = true,
                    actionLabel = if (filteredOut) {
                        stringResource(Res.string.activity_clear_filters)
                    } else {
                        null
                    },
                    onAction = if (filteredOut) viewModel::clearFilters else null,
                )
            } else {
                GlassSection {
                    entries.forEachIndexed { index, entry ->
                        JournalRow(entry = entry, onClick = { selected = entry })
                        if (index != entries.lastIndex) SettingsDivider()
                    }
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
        }
    }

    selected?.let { entry ->
        NudgeySettingsDialog(
            title = stringResource(Res.string.journal_detail_title),
            onDismiss = { selected = null },
        ) {
            JournalDetail(entry)
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            SettingsDialogAction(
                label = stringResource(Res.string.settings_close),
                onClick = { selected = null },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalFilterRow(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = nudgeySemanticColors().textFaint,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
        ) {
            content()
        }
    }
}

@Composable
private fun JournalFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    val shape = NudgeyRadius.PillShape
    val background by animateColorAsState(
        targetValue = if (selected) {
            nudgeySemanticColors().lime.copy(alpha = 0.18f)
        } else {
            nudgeySemanticColors().glassSoft.copy(alpha = 0.24f)
        },
        animationSpec = settingsSelectionSpec(),
        label = "journalFilterBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            nudgeySemanticColors().lime.copy(alpha = 0.55f)
        } else {
            nudgeySemanticColors().borderSoft
        },
        animationSpec = settingsSelectionSpec(),
        label = "journalFilterBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) nudgeySemanticColors().text else nudgeySemanticColors().textMuted,
        animationSpec = settingsSelectionSpec(),
        label = "journalFilterText",
    )
    Row(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .selectableChip(selected = selected, label = label, onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            maxLines = 1,
        )
    }
}

private fun Modifier.selectableChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
): Modifier = this.then(
    Modifier
        .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
        .semantics { contentDescription = label },
)

@Composable
private fun JournalRow(entry: FocusJournalEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium)
            .testTag("journal_row_${entry.sessionId}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIconTile(
            icon = Icons.Outlined.Timer,
            tint = nudgeySemanticColors().blue,
            container = nudgeySemanticColors().blue.copy(alpha = 0.14f),
        )
        Column(modifier = Modifier.padding(start = NudgeySpacing.Medium).weight(1f)) {
            Text(
                text = entry.intention?.takeIf { it.isNotBlank() }
                    ?: stringResource(Res.string.journal_no_intention),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = nudgeySemanticColors().text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(entry.durationMinutes)
                    append(' ')
                    append(stringResource(Res.string.focus_settings_min))
                    entry.tag?.let {
                        append(" · ")
                        append(tagLabel(it))
                    }
                    entry.mood?.let {
                        append(" · ")
                        append(moodLabel(it))
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = nudgeySemanticColors().textMuted,
            )
        }
        entry.mood?.let { mood ->
            Text(
                text = moodLabel(mood),
                style = MaterialTheme.typography.labelSmall,
                color = nudgeySemanticColors().lime,
            )
        }
    }
}

@Composable
private fun JournalDetail(entry: FocusJournalEntry) {
    Column(verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small)) {
        JournalDetailRow(
            label = stringResource(Res.string.journal_intention),
            value = entry.intention?.takeIf { it.isNotBlank() }
                ?: stringResource(Res.string.journal_no_intention),
        )
        JournalDetailRow(
            label = stringResource(Res.string.journal_duration_label),
            value = "${entry.durationMinutes} ${stringResource(Res.string.focus_settings_min)}",
        )
        entry.mood?.let {
            JournalDetailRow(
                label = stringResource(Res.string.journal_mood_label),
                value = moodLabel(it),
            )
        }
        entry.tag?.let {
            JournalDetailRow(
                label = stringResource(Res.string.journal_tag_label),
                value = tagLabel(it),
            )
        }
    }
}

@Composable
private fun JournalDetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            text = label,
            modifier = Modifier.width(96.dp),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textMuted,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = nudgeySemanticColors().text,
        )
    }
}

@Composable
private fun moodLabel(mood: FocusReflectionMood): String = when (mood) {
    FocusReflectionMood.DISTRACTED -> stringResource(Res.string.focus_reflection_distracted)
    FocusReflectionMood.OKAY -> stringResource(Res.string.focus_reflection_okay)
    FocusReflectionMood.FOCUSED -> stringResource(Res.string.focus_reflection_focused)
}

@Composable
private fun tagLabel(tag: String): String = when (tag) {
    "study" -> stringResource(Res.string.focus_tag_study)
    "work" -> stringResource(Res.string.focus_tag_work)
    "creative" -> stringResource(Res.string.focus_tag_creative)
    "reading" -> stringResource(Res.string.focus_tag_reading)
    else -> tag
}