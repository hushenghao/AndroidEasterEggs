package com.dede.android_eggs.composable

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PaddingValuesExtTest {

    @Test
    fun `plus and minus combine padding values in LTR and RTL`() {
        val base = PaddingValues(start = 10.dp, top = 8.dp, end = 20.dp, bottom = 12.dp)
        val extra = PaddingValues(start = 4.dp, top = 2.dp, end = 6.dp, bottom = 3.dp)

        val sum = base + extra
        assertEquals(14.dp, sum.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(26.dp, sum.calculateRightPadding(LayoutDirection.Ltr))
        assertEquals(10.dp, sum.calculateTopPadding())
        assertEquals(15.dp, sum.calculateBottomPadding())
        assertEquals(26.dp, sum.calculateLeftPadding(LayoutDirection.Rtl))
        assertEquals(14.dp, sum.calculateRightPadding(LayoutDirection.Rtl))

        val diff = base - extra
        assertEquals(6.dp, diff.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(14.dp, diff.calculateRightPadding(LayoutDirection.Ltr))
        assertEquals(6.dp, diff.calculateTopPadding())
        assertEquals(9.dp, diff.calculateBottomPadding())
    }

    @Test
    fun `asInsets converts dp padding to rounded px insets`() {
        val padding = PaddingValues(start = 10.dp, top = 5.dp, end = 12.dp, bottom = 8.dp)
        val insets = padding.asInsets()
        val density = Density(density = 2f)

        assertEquals(20, insets.getLeft(density, LayoutDirection.Ltr))
        assertEquals(10, insets.getTop(density))
        assertEquals(24, insets.getRight(density, LayoutDirection.Ltr))
        assertEquals(16, insets.getBottom(density))

        assertEquals(24, insets.getLeft(density, LayoutDirection.Rtl))
        assertEquals(20, insets.getRight(density, LayoutDirection.Rtl))
    }

    @Test
    fun `OperatorPaddingValues equals and hashCode respect operands and operator`() {
        val a = PaddingValues(10.dp)
        val b = PaddingValues(4.dp)

        val plus1 = a + b
        val plus2 = a + b
        val minus = a - b

        assertEquals(plus1, plus2)
        assertEquals(plus1.hashCode(), plus2.hashCode())
        assertNotEquals(plus1, minus)
        assertEquals(a.asInsets(), a.asInsets())
        assertEquals(a.asInsets().hashCode(), a.asInsets().hashCode())
    }
}
