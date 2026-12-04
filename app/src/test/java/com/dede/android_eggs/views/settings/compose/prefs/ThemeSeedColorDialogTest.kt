package com.dede.android_eggs.views.settings.compose.prefs

import androidx.compose.ui.graphics.luminance
import com.dede.android_eggs.views.theme.customEasterEggColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeSeedColorDialogTest {

    @Test
    fun hueRangeEnd_roundTripsWithoutWrappingToZero() {
        val seedColor = seedColorOfHue(HUE_RANGE_END)
        val roundTrippedHue = hueOfSeedColor(seedColor)
        assertTrue(
            "Expected HUE_RANGE_END ($HUE_RANGE_END) to round-trip near upper end, but got $roundTrippedHue",
            roundTrippedHue > 350f,
        )
    }

    @Test
    fun hueZero_roundTripsNearZero() {
        val seedColor = seedColorOfHue(0f)
        val roundTrippedHue = hueOfSeedColor(seedColor)
        assertTrue(
            "Expected 0f to round-trip near 0°, but got $roundTrippedHue",
            roundTrippedHue < 10f,
        )
    }

    @Test
    fun hueTrackColors_matchCustomSchemePrimaryForAllModes() {
        val modes = listOf(
            false to false, // light
            true to false,  // dark
            true to true,   // amoled
        )
        for ((isDark, isAmoled) in modes) {
            val trackColors = hueTrackColors(isDark = isDark, isAmoled = isAmoled)
            val stopCount = trackColors.size - 1
            trackColors.forEachIndexed { index, color ->
                val stopHue = index * HUE_RANGE_END / stopCount
                val expectedPrimary = customEasterEggColorScheme(
                    seedColor = seedColorOfHue(stopHue),
                    isDark = isDark,
                    isAmoled = isAmoled,
                ).primary
                assertEquals(
                    "Mismatch at index=$index (isDark=$isDark, isAmoled=$isAmoled)",
                    expectedPrimary,
                    color,
                )
            }
        }
    }

    @Test
    fun hueTrackColors_amoledIsDarkerThanStandardDark() {
        val darkTrack = hueTrackColors(isDark = true, isAmoled = false)
        val amoledTrack = hueTrackColors(isDark = true, isAmoled = true)
        assertEquals(darkTrack.size, amoledTrack.size)
        darkTrack.zip(amoledTrack).forEachIndexed { index, (darkColor, amoledColor) ->
            assertTrue(
                "Expected AMOLED track color at index=$index to be darker than dark mode",
                amoledColor.luminance() < darkColor.luminance(),
            )
        }
    }
}
