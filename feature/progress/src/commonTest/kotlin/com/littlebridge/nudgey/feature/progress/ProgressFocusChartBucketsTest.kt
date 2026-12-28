package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The Field Notes focus chart is anchored to the page date range: its buckets
 * must never reach before the selected range starts. Regression coverage for
 * HF-130-4, where "This Week" on a Monday still charted the trailing seven
 * days (six of them outside the selected week).
 */
class ProgressFocusChartBucketsTest {

    private fun day(year: Int, month: Int, dayOfMonth: Int): Long =
        ProgressDates.epochDayFromCivil(year, month, dayOfMonth)

    @Test
    fun dailyBucketsStayInsideASingleDayThisWeekSpan() {
        // Monday 2026-12-07: the elapsed "this week" span is that one day.
        val span = DateSpan(day(2026, 12, 7), day(2026, 12, 7))

        val buckets = focusChartBuckets(span, FocusChartMode.DAILY)

        assertEquals(listOf(span), buckets)
    }

    @Test
    fun weeklyBucketsClipToTheSelectedSpan() {
        val span = DateSpan(day(2026, 1, 15), day(2026, 3, 10))

        val buckets = focusChartBuckets(span, FocusChartMode.WEEKLY)

        assertTrue(buckets.all { it.start >= span.start && it.end <= span.end })
        assertEquals(span.start, buckets.first().start)
        assertEquals(span.end, buckets.last().end)
        // Consecutive buckets tile the span without gaps or overlaps.
        buckets.zipWithNext().forEach { (a, b) -> assertEquals(a.end + 1, b.start) }
    }

    @Test
    fun weeklyBucketsAlignToMondayWeeks() {
        val span = DateSpan(day(2026, 1, 15), day(2026, 3, 10))

        val buckets = focusChartBuckets(span, FocusChartMode.WEEKLY)

        // Interior buckets are whole Monday-start weeks; only the first and
        // last buckets are clipped by the span edges.
        assertEquals(
            listOf(
                DateSpan(day(2026, 1, 15), day(2026, 1, 18)),
                DateSpan(day(2026, 1, 19), day(2026, 1, 25)),
                DateSpan(day(2026, 1, 26), day(2026, 2, 1)),
                DateSpan(day(2026, 2, 2), day(2026, 2, 8)),
                DateSpan(day(2026, 2, 9), day(2026, 2, 15)),
                DateSpan(day(2026, 2, 16), day(2026, 2, 22)),
                DateSpan(day(2026, 2, 23), day(2026, 3, 1)),
                DateSpan(day(2026, 3, 2), day(2026, 3, 8)),
                DateSpan(day(2026, 3, 9), day(2026, 3, 10)),
            ),
            buckets,
        )
    }

    @Test
    fun monthlyBucketsCoverEachMonthInsideTheSpan() {
        val span = DateSpan(day(2026, 1, 15), day(2026, 3, 10))

        val buckets = focusChartBuckets(span, FocusChartMode.MONTHLY)

        assertEquals(3, buckets.size)
        assertEquals(DateSpan(day(2026, 1, 15), day(2026, 1, 31)), buckets[0])
        assertEquals(DateSpan(day(2026, 2, 1), day(2026, 2, 28)), buckets[1])
        assertEquals(DateSpan(day(2026, 3, 1), day(2026, 3, 10)), buckets[2])
    }
}
