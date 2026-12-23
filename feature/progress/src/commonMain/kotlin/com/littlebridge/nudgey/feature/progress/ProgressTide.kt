package com.littlebridge.nudgey.feature.progress

import androidx.compose.runtime.Immutable
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import kotlin.math.floor

/**
 * Pure logic for the ecosystem Progress chart (Scrub-the-Tide) and streak
 * calendar replacement (Stone Garden). Kept free of composition so the
 * scrub, aggregation and milestone rules are unit-testable and the
 * composables stay declarative.
 */

/**
 * Maps a horizontal pointer position in the tide plot to a column index,
 * clamped to `0..count-1`. A degenerate width or count yields 0 so callers
 * can index safely after the empty case is handled.
 */
internal fun scrubIndexFor(pointerX: Float, chartWidthPx: Float, count: Int): Int {
    if (count <= 0 || chartWidthPx <= 0f) return 0
    return floor((pointerX / chartWidthPx) * count).toInt().coerceIn(0, count - 1)
}

/**
 * Point count above which the reduced-motion tide columns no longer fit at
 * a 48dp touch target each (a phone chart is ~330dp wide, so 8 columns is
 * already below target) and must scroll horizontally instead of squeezing.
 * At or below the threshold the columns keep their equal-weight layout.
 */
internal const val TIDE_SCROLL_COLUMN_THRESHOLD = 8

internal fun tideNeedsHorizontalScroll(count: Int): Boolean =
    count > TIDE_SCROLL_COLUMN_THRESHOLD

/** One day's stone, as shown by the Stone Garden summary card. */
@Immutable
internal data class StoneDaySummary(
    val day: Long,
    val sessions: Int,
    val minutes: Int,
    val mood: DailyMood?,
    val reflection: String?,
)

/**
 * Aggregates one calendar day from already-loaded data.
 *
 * [sessions] may span several days; only sessions completed on [day] count.
 * [reflections] are matched to the day by session id (a reflection carries
 * no date of its own) and the latest completed session with text wins —
 * its intention when present, otherwise its tag. When [sessions] holds no
 * session for [day], [reflections] is taken as the caller-filtered list for
 * that day. [mood] is passed through untouched: callers supply it only for
 * days that have one (today, in the current ViewModel wiring).
 */
internal fun stoneSummary(
    day: Long,
    sessions: List<CompletedFocusSession>,
    mood: DailyMood?,
    reflections: List<FocusReflection>,
): StoneDaySummary {
    val daySessions = sessions.filter { it.completedEpochDay == day }
    val reflectionText = latestReflectionText(daySessions, reflections)
    return StoneDaySummary(
        day = day,
        sessions = daySessions.size,
        minutes = daySessions.sumOf { (it.durationMillis / 60_000L).toInt() },
        mood = mood,
        reflection = reflectionText,
    )
}

private fun reflectionText(reflection: FocusReflection): String? =
    reflection.intention?.takeIf { it.isNotBlank() }
        ?: reflection.tag?.takeIf { it.isNotBlank() }

private fun latestReflectionText(
    daySessions: List<CompletedFocusSession>,
    reflections: List<FocusReflection>,
): String? {
    if (reflections.isEmpty()) return null
    if (daySessions.isEmpty()) {
        // Caller-filtered reflections for a day with no session rows here.
        return reflections.mapNotNull(::reflectionText).lastOrNull()
    }
    val bySessionId = reflections.associateBy { it.sessionId }
    return daySessions
        .sortedBy { it.completedAtEpochMillis }
        .mapNotNull { bySessionId[it.id] }
        .mapNotNull(::reflectionText)
        .lastOrNull()
}

/**
 * A milestone stone blooms when its day either grew the ecosystem to a new
 * stage or reached an existing streak milestone (spec resolution 4).
 */
internal fun isMilestoneStone(
    day: Long,
    stageUpDays: Set<Long>,
    streakMilestoneDays: Set<Long>,
): Boolean = day in stageUpDays || day in streakMilestoneDays

/**
 * Days on which the garden level increased, derived from the cumulative
 * completed-session count in completion order. A level completes at 20
 * sessions and the next session starts the next level (see
 * [gardenProgressFor]), so the stage-up day is the day of the session that
 * first lands in the higher level.
 */
internal fun stageUpDays(sessions: List<CompletedFocusSession>): Set<Long> {
    val ordered = sessions.sortedWith(
        compareBy<CompletedFocusSession> { it.completedAtEpochMillis }.thenBy { it.id },
    )
    val days = mutableSetOf<Long>()
    var previousLevel = gardenProgressFor(0).level
    ordered.forEachIndexed { index, session ->
        val level = gardenProgressFor(index + 1).level
        if (level > previousLevel) {
            days += session.completedEpochDay
        }
        previousLevel = level
    }
    return days
}

/**
 * Days on which a consecutive focused run first reached one of
 * [milestoneThresholds] (the existing streak-milestone day counts).
 */
internal fun streakMilestoneDays(
    completedDays: Collection<Long>,
    milestoneThresholds: Set<Int>,
): Set<Long> {
    if (milestoneThresholds.isEmpty()) return emptySet()
    val days = mutableSetOf<Long>()
    var run = 0
    var previous: Long? = null
    completedDays.distinct().sorted().forEach { day ->
        run = if (previous != null && day == previous + 1) run + 1 else 1
        if (run in milestoneThresholds) days += day
        previous = day
    }
    return days
}
