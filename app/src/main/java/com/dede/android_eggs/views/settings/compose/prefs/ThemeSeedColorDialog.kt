package com.dede.android_eggs.views.settings.compose.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.color_picker.LinearGradientSlider
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.settings_ui.basic.SettingPref
import com.dede.android_eggs.views.main.compose.EasterEggSimpleItem
import com.dede.android_eggs.views.main.util.EasterEggPreviewFactoryRegistry
import com.dede.android_eggs.views.theme.customEasterEggColorScheme
import com.dede.android_eggs.views.theme.isDarkThemeMode
import com.dede.android_eggs.views.theme.rememberEasterEggColorScheme
import com.dede.android_eggs.views.theme.settings.ColorSourcePrefUtil
import com.dede.android_eggs.views.theme.settings.ThemePrefUtil
import com.materialkolor.hct.Hct
import com.dede.android_eggs.resources.R as StringsR

/** One gradient stop per 10 degrees of hue. */
private const val HUE_STOP_COUNT = 36

/**
 * Slider end, just short of 360°. Hue 360 wraps to 0, so a seed stored there converts
 * back to a hue near 0 and the slider would reopen at the far left; 359.9° keeps the
 * rightmost position distinct while looking the same red as the left end.
 */
internal const val HUE_RANGE_END = 359.9f

/** The stored seed's chroma and tone; only its hue affects the theme. */
private const val SEED_CHROMA = 48.0
private const val SEED_TONE = 60.0

/**
 * Picker for the custom theme seed color.
 *
 * [rememberEasterEggColorScheme] derives the scheme with materialkolor's default
 * TonalSpot style, which fixes the chroma and tone of every palette and only reads the
 * seed's HCT hue. Offering saturation / brightness / hex / alpha controls would imply
 * precision the theme discards, so this picker exposes only the hue and previews the
 * resulting scheme instead.
 */
@Composable
fun ThemeSeedColorDialog(
    visible: Boolean,
    initialColor: Color,
    onColorSelected: (Color) -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    if (!visible) {
        return
    }

    val containerSize = LocalWindowInfo.current.containerSize
    val containerHeight = with(LocalDensity.current) {
        containerSize.height.toDp()
    }
    // The egg card preview roughly doubles the dialog height; on short windows
    // (landscape phones, split screen) drop just the card and keep the compact color
    // preview row, so the color swatch and the slider stay visible.
    val showEggCard = containerHeight >= 640.dp

    val initialHue = remember(initialColor) {
        hueOfSeedColor(initialColor)
    }
    var hue by remember(initialColor) { mutableFloatStateOf(initialHue) }
    val seedColor = remember(hue) { seedColorOfHue(hue) }
    val themeMode by ThemePrefUtil.rememberThemeModeState()
    val isDark = isDarkThemeMode(themeMode)
    val isAmoled = themeMode == ThemePrefUtil.AMOLED
    val scheme = rememberEasterEggColorScheme(
        themeMode = themeMode,
        colorSource = ColorSourcePrefUtil.SOURCE_CUSTOM,
        seedColor = seedColor,
    )
    val trackColors = remember(isDark, isAmoled) {
        hueTrackColors(isDark = isDark, isAmoled = isAmoled)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(StringsR.string.pref_title_color_source))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                ThemeSettingsPreview(
                    scheme = scheme,
                    isDark = isDark,
                    showEggCard = showEggCard,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearGradientSlider(
                    modifier = Modifier.fillMaxWidth(),
                    value = hue,
                    colors = trackColors,
                    valueRange = 0f..HUE_RANGE_END,
                    onValueChange = { newValue -> hue = newValue.coerceIn(0f, HUE_RANGE_END) },
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onColorSelected(seedColor)
                },
            ) {
                Text(text = stringResource(android.R.string.ok))
            }
        },
    )
}

/**
 * The app's own UI rendered with the tentative scheme: the home list egg card (when the
 * window is tall enough) and the color source setting row, so the new hue is judged on
 * the actual components.
 */
@Composable
private fun ThemeSettingsPreview(
    scheme: ColorScheme,
    isDark: Boolean,
    showEggCard: Boolean,
    modifier: Modifier = Modifier,
) {
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showEggCard) {
                    // Constructs the same preview egg the compose previews use; no DI needed.
                    val previewEgg = remember {
                        EasterEggPreviewFactoryRegistry.createFirstBaseEasterEgg()
                    }
                    EasterEggSimpleItem(
                        modifier = Modifier.fillMaxWidth(),
                        base = previewEgg,
                        interactive = false,
                    )
                }

                SettingPref(
                    leadingIcon = {
                        ThemeColorPreview(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(40.dp),
                            scheme = scheme,
                            isDark = isDark,
                            shape = IconShapePrefUtil.getIconShape(),
                        )
                    },
                    title = stringResource(StringsR.string.pref_title_color_source),
                    desc = stringResource(StringsR.string.summary_color_source_custom),
                    interactive = false,
                    trailingContent = {
                        Switch(
                            checked = true,
                            onCheckedChange = null,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    },
                )
            }
        }
    }
}

/**
 * Hue ramp painted with the actual primary color [customEasterEggColorScheme] produces for each
 * hue in the current theme mode (light, dark, or AMOLED), so the track matches the preview above
 * without hardcoding material-kolor spec constants.
 */
internal fun hueTrackColors(isDark: Boolean, isAmoled: Boolean = false): List<Color> {
    return List(HUE_STOP_COUNT + 1) { index ->
        val stopHue = index * HUE_RANGE_END / HUE_STOP_COUNT
        customEasterEggColorScheme(
            seedColor = seedColorOfHue(stopHue),
            isDark = isDark,
            isAmoled = isAmoled,
        ).primary
    }
}

private fun normalizeHue(hue: Float): Float {
    val normalized = hue % 360f
    return if (normalized < 0f) normalized + 360f else normalized
}

internal fun hueOfSeedColor(seedColor: Color): Float {
    return Hct.fromInt(seedColor.toArgb()).hue.toFloat().coerceIn(0f, HUE_RANGE_END)
}

internal fun seedColorOfHue(hue: Float): Color {
    return Color(Hct.from(normalizeHue(hue).toDouble(), SEED_CHROMA, SEED_TONE).toInt())
}
