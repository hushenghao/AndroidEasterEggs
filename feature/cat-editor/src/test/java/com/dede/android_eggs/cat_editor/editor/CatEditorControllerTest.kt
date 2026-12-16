package com.dede.android_eggs.cat_editor.editor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

class CatEditorControllerTest {

    @Test
    fun updateColors_updatesSnapshotAndResetsGraphicsLayer() {
        val controller = CatEditorControllerImpl(seed = 42L).apply {
            defaultGraphicsLayerScale = 1.5f
            zoom = 3.0f
            offsetState.value = Offset(12f, 24f)
            selectPart = 2
        }
        val inputColors = mutableListOf(Color.Red, Color.Green, Color.Blue)

        controller.updateColors(inputColors)
        inputColors[0] = Color.Black

        assertEquals(listOf(Color.Red, Color.Green, Color.Blue), controller.colorList)
        assertEquals(1.5f, controller.zoom, 0f)
        assertEquals(Offset.Zero, controller.offsetState.value)
        assertEquals(CatEditorController.UNSELECTED_PART, controller.selectPart)
        assertFalse(controller.hasSelectedPart)
    }

    @Test
    fun setSelectedPartColor_updatesPartAndClearsSelection() {
        val controller = CatEditorControllerImpl(seed = 100L)
        val initialColors = controller.colorList
        val targetColor = if (initialColors[1] == Color.Magenta) Color.Cyan else Color.Magenta

        // No-op when no part is selected
        controller.setSelectedPartColor(targetColor)
        assertSame(initialColors, controller.colorList)

        // Setting a different color produces a new list and clears selection
        controller.selectPart = 1
        controller.setSelectedPartColor(targetColor)
        assertNotSame(initialColors, controller.colorList)
        assertNotEquals(initialColors, controller.colorList)
        assertEquals(targetColor, controller.colorList[1])
        assertEquals(CatEditorController.UNSELECTED_PART, controller.selectPart)

        // Setting the same color keeps the existing list instance and clears selection
        val afterFirstChange = controller.colorList
        controller.selectPart = 1
        controller.setSelectedPartColor(targetColor)
        assertSame(afterFirstChange, controller.colorList)
        assertEquals(CatEditorController.UNSELECTED_PART, controller.selectPart)
    }
}
