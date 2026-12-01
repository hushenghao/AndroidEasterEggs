package com.dede.basic.utils

import androidx.appcompat.app.AppCompatDelegate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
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

    private val formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(pattern, locale).withZone(ZoneId.systemDefault())

    fun format(temporal: TemporalAccessor): String {
        return formatter.format(temporal)
    }
}
