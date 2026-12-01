package com.dede.android_eggs.views.theme

import android.content.Context
import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.dede.android_eggs.system_colors.SystemTonalColors
import com.dede.android_eggs.views.theme.settings.ColorSourcePrefUtil
import com.dede.android_eggs.settings_state.ProvideAppSettingsState
import com.dede.android_eggs.views.theme.settings.ThemePrefUtil
import com.materialkolor.material3.dynamicColorScheme

private const val TAG = "Theme"

@Composable
fun rememberEasterEggColorScheme(
    themeMode: Int,
    colorSource: Int,
    seedColor: Color,
): ColorScheme {
    val isDark = when (themeMode) {
        ThemePrefUtil.FOLLOW_SYSTEM -> isSystemInDarkTheme()
        ThemePrefUtil.AMOLED,
        ThemePrefUtil.DARK -> true
        ThemePrefUtil.LIGHT -> false
        else -> {
            Log.w(TAG, "rememberEasterEggColorScheme: Unknown theme mode $themeMode")
            false
        }
    }
    val context: Context = LocalContext.current
    val wallpaperSeedColor = if (
        colorSource == ColorSourcePrefUtil.SOURCE_DYNAMIC &&
        !ColorSourcePrefUtil.isDynamicColorSupported()
    ) {
        // The wallpaper tonal palette is initialized at app startup on pre-S devices and
        // feeds both this theme and the egg system colors, see WallpaperTonalColors.
        rememberWallpaperSeedColor(defaultColor = defaultSeedColor)
    } else defaultSeedColor
    return remember(themeMode, colorSource, seedColor, wallpaperSeedColor) {
        val colorScheme = when (colorSource) {
            ColorSourcePrefUtil.SOURCE_DEFAULT -> {
                dynamicColorScheme(seedColor = defaultSeedColor, isDark = isDark)
            }
            ColorSourcePrefUtil.SOURCE_CUSTOM -> {
                dynamicColorScheme(seedColor = seedColor, isDark = isDark)
            }
            ColorSourcePrefUtil.SOURCE_DYNAMIC -> {
                if (ColorSourcePrefUtil.isDynamicColorSupported()) {
                    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                } else {
                    dynamicColorScheme(seedColor = wallpaperSeedColor, isDark = isDark)
                }
            }
            else -> {
                Log.w(TAG, "rememberEasterEggColorScheme: Unknown color source $colorSource")
                dynamicColorScheme(seedColor = defaultSeedColor, isDark = isDark)
            }
        }
        if (themeMode == ThemePrefUtil.AMOLED) {
            colorScheme.toAmoled()
        } else {
            colorScheme
        }
    }
}

fun ColorScheme.toAmoled(): ColorScheme {
    fun Color.darken(fraction: Float = 0.5f): Color =
        Color(toArgb().blend(Color.Black.toArgb(), fraction))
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

internal var currentColorScheme: ColorScheme = lightColorScheme()
    private set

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
    updateGlobalColorScheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val rawColors = rememberEasterEggColorScheme(themeMode, colorSource, seedColor)
    val baseContext = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    // Sync during composition (not LaunchedEffect) so downstream composables reload XML
    // drawables against the updated ResourcesLoader palette in the same frame; return
    // rawColors to satisfy RememberReturnType.
    val colors = remember(baseContext, rawColors, updateGlobalColorScheme, isInspectionMode) {
        if (!isInspectionMode && updateGlobalColorScheme) {
            SystemTonalColors.syncWithSettings(baseContext)
        }
        rawColors
    }

    LaunchedEffect(updateGlobalColorScheme, colors) {
        if (updateGlobalColorScheme) {
            currentColorScheme = colors.copy()
        }
    }
    ProvideAppSettingsState {
        MaterialTheme(
            colorScheme = colors,
            content = content,
        )
    }
}
