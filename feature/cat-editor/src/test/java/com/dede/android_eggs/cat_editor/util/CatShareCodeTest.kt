package com.dede.android_eggs.cat_editor.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.dede.android_eggs.cat_editor.model.CatPartColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatShareCodeTest {

    @Test
    fun encodeWithoutColorsReturnsPlainHttpsLink() {
        val seed = 123456789L
        assertEquals(
            "https://hushenghao.github.io/AndroidEasterEggs/cat/?seed=123456789",
            CatShareCode.encode(seed),
        )
    }

    @Test
    fun encodeWithDefaultSeedColorsOmitsColorsQuery() {
        val seed = 42L
        val defaultColors = CatPartColors.colors(seed).toList()
        assertEquals(
            "https://hushenghao.github.io/AndroidEasterEggs/cat/?seed=42",
            CatShareCode.encode(seed, defaultColors),
        )
    }

    @Test
    fun encodeAndDecodeCustomColorsRoundTrips() {
        val seed = -987654321L
        val colors = CatPartColors.colors(seed).toMutableList().apply {
            this[0] = Color(0x80123456.toInt())
            this[24] = Color(0xFFFF5722.toInt())
            this[26] = Color.Transparent
        }

        val link = CatShareCode.encode(seed, colors)
        assertTrue(
            link.startsWith(
                "https://hushenghao.github.io/AndroidEasterEggs/cat/?seed=-987654321&colors="
            )
        )

        val decoded = CatShareCode.decode(link)
        assertEquals(seed, decoded?.seed)
        val decodedColors = decoded?.colors
        assertEquals(colors.size, decodedColors?.size)
        for (i in colors.indices) {
            assertEquals("Color mismatch at index $i", colors[i].toArgb(), decodedColors!![i].toArgb())
        }
    }

    @Test
    fun decodeLegacyEggSchemeLinksRemainsSupported() {
        val seed = 777L
        val plain = CatShareCode.decode("  egg://easter_egg/cat_editor/777  ")
        assertEquals(seed, plain?.seed)
        assertNull(plain?.colors)

        val customColors = CatPartColors.colors(seed).toMutableList().apply {
            this[0] = Color(0xFF00BCD4.toInt())
        }
        val legacyLink = "egg://easter_egg/cat_editor/$seed?colors=${CatShareCode.encodeColors(customColors)}"
        val decoded = CatShareCode.decode(legacyLink)
        assertEquals(seed, decoded?.seed)
        assertEquals(customColors.map(Color::toArgb), decoded?.colors?.map(Color::toArgb))
    }

    @Test
    fun decodeInvalidInputsReturnsNull() {
        assertNull(CatShareCode.decode(""))
        assertNull(CatShareCode.decode("12345"))
        assertNull(CatShareCode.decode("egg://easter_egg/cat_editor/not_a_number"))
        assertNull(CatShareCode.decode("https://hushenghao.github.io/AndroidEasterEggs/cat/"))
        assertNull(CatShareCode.decode("https://hushenghao.github.io/AndroidEasterEggs/cat/?seed=abc"))
        assertNull(CatShareCode.decodeColors("not-valid-base64!!!"))
        assertNull(CatShareCode.decodeColors("AAAA")) // wrong byte length
    }
}
