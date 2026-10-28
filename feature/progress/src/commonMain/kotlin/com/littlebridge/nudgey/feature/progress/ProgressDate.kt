package com.littlebridge.nudgey.feature.progress

internal data class CivilDate(
    val year: Int,
    val month: Int,
    val day: Int,
)

internal data class YearMonth(
    val year: Int,
    val month: Int,
)

internal object ProgressDates {

    fun civilFromEpochDay(epochDay: Long): CivilDate {
        var z = epochDay + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val day = doy - (153 * mp + 2) / 5 + 1
        val month = mp + if (mp < 10) 3 else -9
        return CivilDate(
            year = (y + if (month <= 2) 1 else 0).toInt(),
            month = month.toInt(),
            day = day.toInt(),
        )
    }

    fun epochDayFromCivil(year: Int, month: Int, day: Int): Long {
        val y = year - if (month <= 2) 1 else 0
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val mp = month + if (month > 2) -3 else 9
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val next = shiftMonth(YearMonth(year, month), 1)
        return (monthStart(next) - monthStart(YearMonth(year, month))).toInt()
    }

    fun monthStart(yearMonth: YearMonth): Long =
        epochDayFromCivil(yearMonth.year, yearMonth.month, 1)

    fun monthStart(epochDay: Long): YearMonth {
        val date = civilFromEpochDay(epochDay)
        return YearMonth(date.year, date.month)
    }

    fun monthEnd(yearMonth: YearMonth): Long =
        monthStart(yearMonth) + daysInMonth(yearMonth.year, yearMonth.month) - 1

    fun shiftMonth(yearMonth: YearMonth, delta: Int): YearMonth {
        val zeroBased = yearMonth.year * 12 + (yearMonth.month - 1) + delta
        val year = floorDiv(zeroBased, 12)
        val month = floorMod(zeroBased, 12) + 1
        return YearMonth(year, month)
    }

    /** Monday = 0 ... Sunday = 6. */
    fun dayOfWeekMondayZero(epochDay: Long): Int = floorMod(epochDay + 3, 7)

    fun startOfWeek(epochDay: Long): Long = epochDay - dayOfWeekMondayZero(epochDay)

    fun floorDiv(value: Int, divisor: Int): Int {
        val q = value / divisor
        return if (value % divisor != 0 && (value xor divisor) < 0) q - 1 else q
    }

    fun floorMod(value: Int, divisor: Int): Int = value - floorDiv(value, divisor) * divisor

    fun floorMod(value: Long, divisor: Long): Int {
        val q = value / divisor
        val r = value % divisor
        return (if (r != 0L && (r xor divisor) < 0) r + divisor else r).toInt()
    }

    fun daysBetween(start: Long, end: Long): Int = (end - start + 1).toInt()
}

internal data class DateSpan(
    val start: Long,
    val end: Long,
) {
    val days: Int get() = (end - start + 1).toInt().coerceAtLeast(0)
}

internal data class ResolvedRange(
    val display: DateSpan,
    val data: DateSpan,
    val previous: DateSpan,
)
