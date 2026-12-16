package com.dede.android_eggs.composable

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KonfettiControllerTest {

    @Test
    fun `controller toggles visibility via trigger and dismiss`() {
        val controller = KonfettiController(visible = false)
        assertFalse(controller.visible)

        controller.trigger()
        assertTrue(controller.visible)

        controller.dismiss()
        assertFalse(controller.visible)
    }

    @Test
    fun `controller respects initial visible true state`() {
        val controller = KonfettiController(visible = true)
        assertTrue(controller.visible)

        controller.dismiss()
        assertFalse(controller.visible)
    }

    @Test
    fun `DefaultKonfettiColors is non-empty and distinct`() {
        assertTrue(DefaultKonfettiColors.isNotEmpty())
        assertTrue(DefaultKonfettiColors.distinct().size == DefaultKonfettiColors.size)
    }
}
