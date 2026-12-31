package com.dede.android_eggs.cat_editor.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.dede.android_eggs.cat_editor.model.CatPartColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatEditorRecordsTest {

    @Test
    fun patchRecordsUndoAndRedoResolveFullColors() {
        val seed = 100L
        val baseColors = CatPartColors.colors(seed).toList()
        val records = CatEditorRecords(maxSize = 10)
        records.addRecord(CatEditorRecords.seed(seed))

        val c1 = Color(0xFFFF0000.toInt())
        val c2 = Color(0xFF00FF00.toInt())
        records.addColorChange(0, baseColors[0], c1, seed)
        records.addColorChange(24, baseColors[24], c2, seed)

        assertEquals(3, records.recordCount)
        assertTrue(records.rawRecordAt(1) is CatEditorRecords.ColorPatchRecord)
        assertTrue(records.rawRecordAt(2) is CatEditorRecords.ColorPatchRecord)

        val undo1 = records.goBack() as CatEditorRecords.ColorsRecord
        assertEquals(c1.toArgb(), undo1.colors[0].toArgb())
        assertEquals(baseColors[24].toArgb(), undo1.colors[24].toArgb())

        val redo1 = records.goNext() as CatEditorRecords.ColorsRecord
        assertEquals(c1.toArgb(), redo1.colors[0].toArgb())
        assertEquals(c2.toArgb(), redo1.colors[24].toArgb())
        assertFalse(records.canGoNext())
    }

    @Test
    fun identicalColorChangeIsIgnored() {
        val seed = 7L
        val records = CatEditorRecords(maxSize = 10)
        records.addRecord(CatEditorRecords.seed(seed))
        records.addColorChange(0, Color.White, Color.White, seed)

        assertEquals(1, records.recordCount)
        assertFalse(records.canGoBack())
    }

    @Test
    fun evictionMaterializesNewHeadSnapshot() {
        val seed = 55L
        val baseColors = CatPartColors.colors(seed).toList()
        val records = CatEditorRecords(maxSize = 3)
        records.addRecord(CatEditorRecords.seed(seed))

        val c1 = Color(0xFF112233.toInt())
        val c2 = Color(0xFF445566.toInt())
        val c3 = Color(0xFF778899.toInt())
        records.addColorChange(0, baseColors[0], c1, seed)
        records.addColorChange(1, baseColors[1], c2, seed)
        // Evicts SeedRecord; slot 0 must now be materialized ColorsRecord containing c1.
        records.addColorChange(2, baseColors[2], c3, seed)

        assertEquals(3, records.recordCount)
        val head = records.rawRecordAt(0) as CatEditorRecords.ColorsRecord
        assertEquals(c1.toArgb(), head.colors[0].toArgb())
        assertEquals(baseColors[1].toArgb(), head.colors[1].toArgb())

        val step1 = records.goBack() as CatEditorRecords.ColorsRecord
        assertEquals(c1.toArgb(), step1.colors[0].toArgb())
        assertEquals(c2.toArgb(), step1.colors[1].toArgb())
        assertEquals(baseColors[2].toArgb(), step1.colors[2].toArgb())

        val step0 = records.goBack() as CatEditorRecords.ColorsRecord
        assertEquals(c1.toArgb(), step0.colors[0].toArgb())
        assertEquals(baseColors[1].toArgb(), step0.colors[1].toArgb())
        assertFalse(records.canGoBack())
    }
}
