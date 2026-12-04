package com.dede.android_eggs.views.theme

import android.content.Context
import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.dede.android_eggs.system_colors.SystemTonalColors
import com.dede.android_eggs.views.theme.settings.ColorSourcePrefUtil
import com.dede.android_eggs.settings_state.ProvideAppSettingsState
import com.dede.android_eggs.views.theme.settings.ThemePrefUtil
import com.materialkolor.material3.dynamicColorScheme

private const val TAG = "Theme"

@Composable
fun isDarkThemeMode(themeMode: Int): Boolean {
    return when (themeMode) {
        ThemePrefUtil.FOLLOW_SYSTEM -> isSystemInDarkTheme()
        ThemePrefUtil.AMOLED,
        ThemePrefUtil.DARK -> true
        ThemePrefUtil.LIGHT -> false
        else -> {
            Log.w(TAG, "isDarkThemeMode: Unknown theme mode $themeMode")
            false
        }
    }
}

fun customEasterEggColorScheme(
    seedColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false,
): ColorScheme {
    val colorScheme = dynamicColorScheme(seedColor = seedColor, isDark = isDark)
    return if (isAmoled) {
        colorScheme.toAmoled()
    } else {
        colorScheme
    }
}

@Composable
fun rememberEasterEggColorScheme(
    themeMode: Int,
    colorSource: Int,
    seedColor: Color,
): ColorScheme {
    val isDark = isDarkThemeMode(themeMode)
    val context: Context = LocalContext.current
    val wallpaperSeedColor = if (
        colorSource == ColorSourcePrefUtil.SOURCE_DYNAMIC &&
        !ColorSourcePrefUtil.isDynamicColorSupported()
    ) {
        // The wallpaper tonal palette is initialized at app startup on pre-S devices and
        // feeds both this theme and the egg system colors, see WallpaperTonalColors.
        rememberWallpaperSeedColor(defaultColor = defaultSeedColor)
    } else defaultSeedColor
    return remember(themeMode, isDark, colorSource, seedColor, wallpaperSeedColor) {
        val isAmoled = themeMode == ThemePrefUtil.AMOLED
        when (colorSource) {
            ColorSourcePrefUtil.SOURCE_DEFAULT -> {
                customEasterEggColorScheme(
                    seedColor = defaultSeedColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                )
            }
            ColorSourcePrefUtil.SOURCE_CUSTOM -> {
                customEasterEggColorScheme(
                    seedColor = seedColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                )
            }
            ColorSourcePrefUtil.SOURCE_DYNAMIC -> {
                if (ColorSourcePrefUtil.isDynamicColorSupported()) {
                    val colorScheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                    if (isAmoled) colorScheme.toAmoled() else colorScheme
                } else {
                    customEasterEggColorScheme(
                        seedColor = wallpaperSeedColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                    )
                }
            }
            else -> {
                Log.w(TAG, "rememberEasterEggColorScheme: Unknown color source $colorSource")
                customEasterEggColorScheme(
                    seedColor = defaultSeedColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                )
            }
        }
    }
}

fun ColorScheme.toAmoled(): ColorScheme {
    fun Color.darken(fraction: Float = 0.5f): Color {
        val inverseRatio = 1f - fraction
        return copy(
            alpha = alpha * inverseRatio + fraction,
            red = red * inverseRatio,
            green = green * inverseRatio,
            blue = blue * inverseRatio,
        )
    }
    return copy(
        primary = primary.darken(0.3f),
        onPrimary = onPrimary.darken(0.3f),
        primaryContainer = primaryContainer.darken(0.3f),
        onPrimaryContainer = onPrimaryContainer.darken(0.3f),
        inversePrimary = inversePrimary.darken(0.3f),
        secondary = secondary.darken(0.3f),
        onSecondary = onSecondary.darken(0.3f),
        secondaryContainer = secondaryContainer.darken(0.3f),
        onSecondaryContainer = onSecondaryContainer.darken(0.3f),
        tertiary = tertiary.darken(0.3f),
        onTertiary = onTertiary.darken(0.3f),
        tertiaryContainer = tertiaryContainer.darken(0.3f),
        onTertiaryContainer = onTertiaryContainer.darken(0.2f),
        background = Color.Black,
        onBackground = onBackground.darken(0.15f),
        surface = Color.Black,
        onSurface = onSurface.darken(0.15f),
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface.darken(),
        inverseOnSurface = inverseOnSurface.darken(0.2f),
        outline = outline.darken(0.2f),
        outlineVariant = outlineVariant.darken(0.2f),
    )
}

@Composable
fun EasterEggsTheme(
    content: @Composable () -> Unit
) {
    ProvideAppSettingsState {
        val currentThemeMode by ThemePrefUtil.rememberThemeModeState()
        val currentSource by ColorSourcePrefUtil.rememberColorSourceState()
        val currentSeedColor by ColorSourcePrefUtil.rememberSeedColorState()
        EasterEggsTheme(
            themeMode = currentThemeMode,
            colorSource = currentSource,
            seedColor = currentSeedColor,
            content = content,
        )
    }
}

@Composable
fun EasterEggsTheme(
    themeMode: Int,
    colorSource: Int,
    seedColor: Color,
    syncSystemColors: Boolean = true,
    content: @Composable () -> Unit,
) {
    val rawColors = rememberEasterEggColorScheme(themeMode, colorSource, seedColor)
    val baseContext = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    // Sync during composition (not LaunchedEffect) so downstream composables reload XML
    // drawables against the updated ResourcesLoader palette in the same frame; return
    // rawColors to satisfy RememberReturnType.
    val colors = remember(baseContext, rawColors, syncSystemColors, isInspectionMode) {
        if (!isInspectionMode && syncSystemColors) {
            SystemTonalColors.syncWithSettings(baseContext)
        }
        rawColors
    }

    ProvideAppSettingsState {
        MaterialTheme(
            colorScheme = colors,
            content = content,
        )
    }
}
