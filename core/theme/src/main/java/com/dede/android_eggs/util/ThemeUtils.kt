package com.dede.android_eggs.util

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.views.theme.settings.ThemePrefUtil

object ThemeUtils {

    private fun isSystemNightMode(resources: Resources): Boolean {
        return (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
    }

    fun isDarkMode(context: Context): Boolean {
        val themeMode = AppSettings.nightMode.get(context)
        return themeMode == ThemePrefUtil.DARK ||
                themeMode == ThemePrefUtil.AMOLED ||
                (themeMode == ThemePrefUtil.FOLLOW_SYSTEM && isSystemNightMode(context.resources))
    }
}
