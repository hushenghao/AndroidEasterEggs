package com.dede.android_eggs.system_colors

import android.content.Context
import androidx.startup.Initializer
import com.dede.android_eggs.system_colors.wallpaper.WallpaperTonalColors

/**
 * App Startup initializer for `:core:system-colors`: starts wallpaper seed extraction
 * on API 27-30 and registers the API 30+ `ResourcesLoader` overlay lifecycle hook.
 */
class SystemColorsInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        WallpaperTonalColors.initialize(context)
        SystemTonalColors.initialize(context)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
