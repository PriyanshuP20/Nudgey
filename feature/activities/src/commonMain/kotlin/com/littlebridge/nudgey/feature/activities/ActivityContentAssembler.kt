package com.littlebridge.nudgey.feature.activities

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityContentSnapshot
import com.littlebridge.nudgey.core.domain.activity.RemoteActivity
import com.littlebridge.nudgey.core.domain.activity.RemoteActivityCopy
import com.littlebridge.nudgey.core.localization.LocaleController
import org.koin.compose.koinInject

/**
 * Merges the server-driven snapshot with the bundled catalog (task_12).
 *
 * - No snapshot yet (revision 0): bundled catalog exactly as before.
 * - Snapshot present: server list wins (membership/order/fields). Bundled copy
 *   is preferred for shipped ids so hi/es translations keep working; new ids
 *   use server copy (locale → en). A snapshot with zero items means "all
 *   removed" and yields an empty catalog.
 */
object ActivityContentAssembler {

    fun assemble(snapshot: ActivityContentSnapshot, localeTag: String?): List<Activity> {
        if (snapshot.revision <= 0) return ActivityCatalog.activities
        return snapshot.items.mapNotNull { remote -> remote.toActivity(localeTag) }
    }

    fun find(snapshot: ActivityContentSnapshot, id: String?, localeTag: String?): Activity? {
        if (id.isNullOrBlank()) return null
        return if (snapshot.revision <= 0) {
            ActivityCatalog.find(id)
        } else {
            assemble(snapshot, localeTag).firstOrNull { it.id == id }
        }
    }

    private fun RemoteActivity.toActivity(localeTag: String?): Activity? {
        val bundled = ActivityCatalog.find(id)
        val copy = localizedCopy(localeTag)
        val categoryValue = category.toCategory() ?: bundled?.category
        if (categoryValue == null && copy == null) return null
        val resolvedCategory = categoryValue ?: ActivityCategory.MOVE
        // Shipped ids always keep their bundled localized copy.
        val finalCopy = if (bundled != null) null else copy
        if (bundled == null && finalCopy == null) return null

        return Activity(
            id = id,
            title = bundled?.title ?: ActivityText.Remote(finalCopy!!.title),
            shortDescription = bundled?.shortDescription ?: ActivityText.Remote(finalCopy!!.shortDescription),
            whyItHelps = bundled?.whyItHelps ?: ActivityText.Remote(finalCopy!!.whyItHelps),
            category = resolvedCategory,
            durationMinutes = durationMinutes,
            energy = energy.toEnergy() ?: bundled?.energy ?: ActivityEnergy.MEDIUM,
            bestTime = bestTime.toBestTime() ?: bundled?.bestTime ?: ActivityBestTime.ANY_TIME,
            image = ActivityArtRegistry.image(artRef),
            artSlot = ActivityArtRegistry.slot(artRef),
            icon = bundled?.icon ?: resolvedCategory.icon,
            steps = bundled?.steps ?: finalCopy!!.steps.map {
                ActivityStep(ActivityText.Remote(it.title), ActivityText.Remote(it.body))
            },
            tips = bundled?.tips ?: finalCopy!!.tips.map { ActivityText.Remote(it) },
            popularity = popularity,
            addedOrder = addedOrder,
        )
    }

    private fun RemoteActivity.localizedCopy(localeTag: String?): RemoteActivityCopy? {
        val tag = localeTag?.substringBefore('-')?.lowercase()
        return (tag?.let { copy[it] }) ?: copy["en"] ?: copy.values.firstOrNull()
    }

    private fun String.toCategory(): ActivityCategory? =
        ActivityCategory.entries.firstOrNull { it.name == uppercase() }

    private fun String.toEnergy(): ActivityEnergy? =
        ActivityEnergy.entries.firstOrNull { it.name == uppercase() }

    private fun String.toBestTime(): ActivityBestTime? =
        ActivityBestTime.entries.firstOrNull { it.name == uppercase() }
}

/** Current snapshot, collected from the repository. */
@Composable
fun rememberActivityContentSnapshot(): ActivityContentSnapshot {
    val repository = koinInject<ActivityContentRepository>()
    val snapshot by repository.snapshot.collectAsStateWithLifecycle()
    return snapshot
}

@Composable
fun rememberActivityLocaleTag(): String? {
    val localeController = koinInject<LocaleController>()
    val language by localeController.current.collectAsStateWithLifecycle()
    return language.tag
}

/** Assembled activity list (server snapshot ∪ bundled fallback). */
@Composable
fun rememberActivityCatalog(): List<Activity> {
    val snapshot = rememberActivityContentSnapshot()
    val localeTag = rememberActivityLocaleTag()
    return remember(snapshot, localeTag) {
        ActivityContentAssembler.assemble(snapshot, localeTag)
    }
}

/** Single activity resolution for detail/session screens. */
@Composable
fun rememberActivityById(activityId: String?): Activity? {
    val snapshot = rememberActivityContentSnapshot()
    val localeTag = rememberActivityLocaleTag()
    return remember(snapshot, localeTag, activityId) {
        ActivityContentAssembler.find(snapshot, activityId, localeTag)
    }
}