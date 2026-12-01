package com.dede.basic.provider

import androidx.annotation.DrawableRes
import java.time.Month
import java.time.YearMonth
import java.util.Locale

class TimelineEvent(
    val yearMonth: YearMonth,
    val version: AndroidVersion,
    val event: CharSequence,
) {

    constructor(
        year: Int,
        month: Month,
        version: AndroidVersion,
        event: CharSequence,
    ) : this(YearMonth.of(year, month), version, event)

    val year: Int
        get() = yearMonth.year

    val month: Month
        get() = yearMonth.month

    @DrawableRes
    var androidLogo: Int = -1

    val versions: List<AndroidVersion>
        get() = listOf(version)

    companion object {

        @JvmStatic
        fun timelineEvent(version: AndroidVersion, event: CharSequence): TimelineEvent {
            val regex =
                Regex("(January|February|March|April|May|June|July|August|September|October|November|December) +(\\d{4,})")
            val result = regex.find(event)
            if (result == null || result.groups.size < 2) {
                throw IllegalArgumentException("Event mismatch month and year, event: $event")
            }
            val yearStr = result.groups[2]!!.value
            val monthStr = result.groups[1]?.value
            val year: Int
            try {
                year = yearStr.toInt()
            } catch (e: NumberFormatException) {
                throw IllegalArgumentException("Illegal event year, year: $yearStr", e)
            }
            val month = try {
                Month.valueOf(monthStr.orEmpty().uppercase(Locale.ROOT))
            } catch (e: IllegalArgumentException) {
                throw IllegalArgumentException("Illegal event month: $monthStr", e)
            }
            return TimelineEvent(year, month, version, event)
        }
    }
}
