package com.dede.basic.utils

import androidx.appcompat.app.AppCompatDelegate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.time.temporal.TemporalAccessor
import java.util.Locale


class AppLocaleDateFormatter private constructor(pattern: String, locale: Locale) {

    companion object {
        fun getInstance(pattern: String): AppLocaleDateFormatter {
            return AppLocaleDateFormatter(pattern, getApplicationLocale())
        }

        private fun getApplicationLocale(): Locale {
            val locales = AppCompatDelegate.getApplicationLocales()
            return if (locales.isEmpty) {
                Locale.getDefault()
            } else {
                locales.get(0) ?: Locale.getDefault()
            }
        }
    }

    // Zone-less formatter for temporals that already carry their own fields (YearMonth,
    // Month, LocalDateTime). ZoneId.systemDefault() is applied on demand only for
    // instant-based temporals that need the system zone to resolve date/time fields.
    //
    // A zone-bound formatter must not be applied to zone-less temporals: on API < 26
    // java.time comes from desugar_jdk_libs, whose ZoneRules falls back to java.util.TimeZone.
    // DateTimePrintContext then calls ZoneId.normalized() -> ZoneRules.isFixedOffset(), and
    // isFixedOffset() -> previousTransition() indexes an empty transition array for zones whose
    // rules have no transitions in the queried year, throwing ArrayIndexOutOfBoundsException
    // (length=0; index=-1). See issue #1067 (America/Santo_Domingo).
    private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern(pattern, locale)

    fun format(temporal: TemporalAccessor): String {
        val selected = if (temporal.isSupported(ChronoField.INSTANT_SECONDS)) {
            formatter.withZone(ZoneId.systemDefault())
        } else {
            formatter
        }
        return selected.format(temporal)
    }
}
