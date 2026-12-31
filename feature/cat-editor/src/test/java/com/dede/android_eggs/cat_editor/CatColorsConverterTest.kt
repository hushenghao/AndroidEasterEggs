package com.dede.android_eggs.cat_editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.dede.android_eggs.cat_editor.model.CatPartColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatColorsConverterTest {

    private val converter = CatColorsConverter()

    @Test
    fun roundTripsValidColorList() {
        val original = CatPartColors.colors(123L).toList()
        val serialized = converter.colorsToString(original)
        val restored = converter.stringToColors(serialized)

        assertEquals(original.size, restored?.size)
        for (i in original.indices) {
            assertEquals(original[i].toArgb(), restored!![i].toArgb())
        }
    }

    @Test
    fun returnsNullForMalformedOrInvalidLengthInputs() {
        assertNull(converter.stringToColors(null))
        assertNull(converter.stringToColors(""))
        assertNull(converter.stringToColors("   "))
        assertNull(converter.stringToColors("1,2,3"))
        val badToken = List(CatPartColors.COLOR_SIZE) { if (it == 5) "oops" else "0" }.joinToString(",")
        assertNull(converter.stringToColors(badToken))
    }

    @Test
    fun parsesValuesWithSurroundingWhitespace() {
        val expected = List(CatPartColors.COLOR_SIZE) { Color(it) }
        val spaced = expected.joinToString(separator = " , ") { it.toArgb().toString() }
        val restored = converter.stringToColors(spaced)

        assertEquals(expected.map(Color::toArgb), restored?.map(Color::toArgb))
    }
}
