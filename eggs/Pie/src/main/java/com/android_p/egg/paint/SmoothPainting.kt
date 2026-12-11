/*
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android_p.egg.paint

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import androidx.core.graphics.createBitmap
import androidx.core.graphics.get
import java.util.concurrent.TimeUnit
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * A replacement for [Painting] that no longer depends on the touch pressure range of the device.
 *
 * Finger "pressure" is derived from the contact area: it starts around 0.4 even for the lightest
 * touch and jitters while the finger rolls, and the platform offers no way to know the usable range
 * (AOSP kept a per-device estimate in the "touch.stats" system setting). So for fingers the stroke
 * width follows the drawing speed instead (slow is wide, fast is thin), smoothed so it never jumps,
 * and a stroke ends with a tapered tip. Styluses report a real pressure and keep using it. The speed is
 * measured against time, so strokes look the same on screens with different touch sampling rates.
 *
 * Changes from the AOSP [Painting]:
 * - The pressure range ("touch.stats" in Settings.System) is gone, and with it every Settings.System access.
 * - Finger strokes follow the drawing speed instead of the pressure; the width follows the distance the finger
 *   travelled rather than the number of samples, so a resting finger does not swell the stroke into a blob.
 * - Finger strokes end with a tapered tip; styluses already thin out with their pressure.
 * - The brush width is set by PaintActivity, which also lowered the largest brush from 100dp to 30dp.
 * - Rewritten in a more idiomatic Kotlin; drawing, zen mode fading and orientation changes are unchanged.
 */
class SmoothPainting @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle), SpotFilter.Plotter {

    var zenMode = true
        set(value) {
            if (field != value) {
                field = value
                removeCallbacks(fadeRunnable)
                if (value && isAttachedToWindow) {
                    handler.postDelayed(fadeRunnable, ZEN_RATE)
                }
            }
        }

    var paperColor = Color.WHITE

    var paintColor: Int
        get() = paint.color
        set(value) {
            paint.color = value
        }

    /** The brush width of a full-width stroke; set by PaintActivity, which owns the brush palette. */
    var brushWidth = 1f

    private var bitmap: Bitmap? = null
    private var bitmapCanvas: Canvas? = null
    private val bitmapLock = Any()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val filter = SpotFilter(10, 0.5f, 0.9f, this)

    // The last circle drawn by the current stroke; a negative radius means the stroke has not started.
    private var lastX = 0f
    private var lastY = 0f
    private var lastRadius = -1f

    private val fingerSpeed = FingerSpeed(resources.displayMetrics.density)
    private var lastEventTime = 0L
    private val recentRadii = RecentRadii(TAPER_RADIUS_WINDOW)

    // True while the samples still buffered by the filter are flushed after the finger lifted. Their
    // positions converge on the last point, which would read as "slow" and distort the speed tracking.
    private var finishingStroke = false

    private val isStylus: Boolean
        get() = filter.lastTool == MotionEvent.TOOL_TYPE_STYLUS ||
                filter.lastTool == MotionEvent.TOOL_TYPE_ERASER

    private val fadeRunnable = object : Runnable {
        private val fadePaint = Paint()

        override fun run() {
            val canvas = bitmapCanvas
            val bitmap = bitmap
            if (canvas != null && bitmap != null) {
                fadePaint.colorFilter =
                    if (paperColor.and(0xFF) > 0x80) FADE_TO_WHITE else FADE_TO_BLACK
                synchronized(bitmapLock) {
                    canvas.drawBitmap(bitmap, 0f, 0f, fadePaint)
                }
                invalidate()
            }
            postDelayed(this, ZEN_RATE)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        setupBitmaps()

        if (zenMode) {
            handler.postDelayed(fadeRunnable, ZEN_RATE)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        setupBitmaps()
    }

    override fun onDetachedFromWindow() {
        if (zenMode) {
            removeCallbacks(fadeRunnable)
        }
        super.onDetachedFromWindow()
    }

    override fun onApplyWindowInsets(insets: WindowInsets?): WindowInsets {
        if (insets != null && bitmapCanvas == null) {
            setupBitmaps()
        }
        return super.onApplyWindowInsets(insets)
    }

    fun onTrimMemory() {
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event == null || bitmapCanvas == null) return super.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastRadius = -1f
                fingerSpeed.reset()
                recentRadii.clear()
                lastEventTime = event.eventTime
                filter.add(event)
            }

            MotionEvent.ACTION_MOVE -> {
                trackSampleInterval(event)
                filter.add(event)
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                trackSampleInterval(event)
                filter.add(event)
                finishingStroke = true
                filter.finish()
                finishingStroke = false
                drawTaperedTip()
            }
        }

        invalidate()
        return true
    }

    /**
     * The touch sampling rate differs between devices (60Hz to 360Hz), so the speed has to be measured
     * against time. An event batches the samples since the previous one; their average spacing is the
     * time since the previous event divided by their number.
     */
    private fun trackSampleInterval(event: MotionEvent) {
        val samples = event.historySize + 1
        val seconds = (event.eventTime - lastEventTime) / 1000f / samples
        lastEventTime = event.eventTime
        fingerSpeed.sampleInterval = maxOf(seconds, MIN_SAMPLE_INTERVAL_SECONDS)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        bitmap?.let { canvas.drawBitmap(it, 0f, 0f, paint) }
    }

    override fun plot(s: MotionEvent.PointerCoords) {
        val canvas = bitmapCanvas ?: return
        synchronized(bitmapLock) {
            val distance = if (lastRadius >= 0) hypot(s.x - lastX, s.y - lastY) else 0f
            if (distance > 0f && !finishingStroke) {
                fingerSpeed.update(s.x - lastX, s.y - lastY, distance)
            }

            val radius = maxOf(1f, widthFraction(s) * brushWidth)
            if (!finishingStroke) {
                recentRadii.add(radius)
            }

            if (lastRadius >= 0) {
                drawSegment(canvas, s.x, s.y, radius, distance)
            }
            canvas.drawCircle(s.x, s.y, radius, paint)

            lastX = s.x
            lastY = s.y
            lastRadius = radius
        }
    }

    /** The stroke width as a fraction of the [brushWidth], in 0..1. */
    private fun widthFraction(s: MotionEvent.PointerCoords): Float {
        if (isStylus) {
            val pressure = s.pressure.coerceIn(0f, 1f)
            return pressure * pressure
        }
        return fingerSpeed.width
    }

    /** Fills the gap between the last circle and the one at [x], [y] with circles of growing radius. */
    private fun drawSegment(canvas: Canvas, x: Float, y: Float, radius: Float, distance: Float) {
        if (distance <= 1f || lastRadius + radius <= 1f) return

        val steps = (2 * distance / minOf(4f, lastRadius + radius)).toInt()
        for (i in 1 until steps) { // the circle at the end is drawn by the caller
            val t = i / steps.toFloat()
            canvas.drawCircle(
                lastX + (x - lastX) * t,
                lastY + (y - lastY) * t,
                lastRadius + (radius - lastRadius) * t,
                paint
            )
        }
    }

    /**
     * Extends a finger stroke with a tip that keeps moving in the last direction and thins out to a point.
     * A stroke that stopped before the finger lifted has no speed left and keeps its round end.
     */
    private fun drawTaperedTip() {
        val canvas = bitmapCanvas
        if (canvas == null || lastRadius < 0 || isStylus) return

        val length = fingerSpeed.averageSpeed * TAPER_DURATION_SECONDS
        val startRadius = recentRadii.thinnest(lastRadius)
        if (length < startRadius * TAPER_MIN_LENGTH_RATIO) return

        synchronized(bitmapLock) {
            val pieces = maxOf(1, (length / 2f).toInt())
            for (i in 1..pieces) {
                val t = i / pieces.toFloat()
                // Zero slope at the start so the tip blends into the round end instead of forming a corner.
                val radius = maxOf(1f, startRadius * (1f - t * t))
                canvas.drawCircle(
                    lastX + fingerSpeed.directionX * length * t,
                    lastY + fingerSpeed.directionY * length * t,
                    radius,
                    paint
                )
            }
        }
    }

    // public api

    fun clear() {
        bitmap = null
        setupBitmaps()
        invalidate()
    }

    fun sampleAt(x: Float, y: Float): Int {
        val bitmap = bitmap ?: return Color.BLACK
        val localX = (x - left).toInt()
        val localY = (y - top).toInt()
        if (localX !in 0 until bitmap.width || localY !in 0 until bitmap.height) {
            return Color.BLACK
        }
        return bitmap[localX, localY]
    }

    fun invertContents() {
        val canvas = bitmapCanvas ?: return
        val bitmap = bitmap ?: return
        val invertPaint = Paint().apply { colorFilter = INVERT }
        synchronized(bitmapLock) {
            canvas.drawBitmap(bitmap, 0f, 0f, invertPaint)
        }
        invalidate()
    }

    private fun setupBitmaps() {
        val metrics = resources.displayMetrics
        val width = metrics.widthPixels
        val height = metrics.heightPixels

        val oldBitmap = bitmap
        val newBitmap =
            if (oldBitmap != null && oldBitmap.width == width && oldBitmap.height == height) {
                oldBitmap
            } else {
                createBitmap(width, height)
            }
        val canvas = Canvas(newBitmap)

        if (oldBitmap == null) {
            canvas.drawColor(paperColor)
        } else {
            if (oldBitmap.isPortrait != newBitmap.isPortrait) {
                // orientation change. let's rotate things so they fit better
                canvas.setMatrix(rotationBetween(oldBitmap, newBitmap))
            }
            // paint the old artwork atop the new
            canvas.drawBitmap(oldBitmap, 0f, 0f, paint)
            canvas.setMatrix(Matrix())
        }

        bitmap = newBitmap
        bitmapCanvas = canvas
    }

    private val Bitmap.isPortrait: Boolean
        get() = width < height

    private fun rotationBetween(old: Bitmap, new: Bitmap) = Matrix().apply {
        if (new.width > new.height) {
            // now landscape
            postRotate(-90f)
            postTranslate(0f, new.height.toFloat())
        } else {
            // now portrait
            postRotate(90f)
            postTranslate(new.width.toFloat(), 0f)
        }
        if (new.width != old.height || new.height != old.width) {
            postScale(new.width.toFloat() / old.height, new.height.toFloat() / old.width)
        }
    }

    /**
     * Follows the drawing speed of a finger stroke and derives the stroke [width] from it.
     */
    private class FingerSpeed(private val density: Float) {
        /** Stroke width as a fraction of the brush width, in 0..1. */
        var width = INITIAL_WIDTH
            private set

        /** Smoothed drawing speed, in px per second. */
        var averageSpeed = 0f
            private set

        /** Time between two samples in seconds, set from the event times before each sample is taken. */
        var sampleInterval = DEFAULT_SAMPLE_INTERVAL_SECONDS

        var directionX = 0f
            private set
        var directionY = 0f
            private set

        fun reset() {
            width = INITIAL_WIDTH
            averageSpeed = 0f
        }

        /** Takes a step of [distance] px, [dx] and [dy] being its components. */
        fun update(dx: Float, dy: Float, distance: Float) {
            val speed = distance / sampleInterval
            averageSpeed += (speed - averageSpeed) * (1f - exp(-sampleInterval / SPEED_SMOOTHING_SECONDS))
            directionX = dx / distance
            directionY = dy / distance

            // The square root makes the width react already at moderate speeds instead of only on flicks.
            val relativeSpeed = sqrt((speed / (FASTEST_SPEED_DP_PER_SECOND * density)).coerceIn(0f, 1f))
            val targetWidth = 1f - relativeSpeed * (1f - MIN_WIDTH)

            val followDp = if (targetWidth < width) THINNING_DISTANCE_DP else WIDENING_DISTANCE_DP
            val follow = 1f - exp(-distance / (followDp * density))
            width += (targetWidth - width) * follow
        }

        companion object {
            // Width a stroke starts with, and the width of the fastest strokes.
            private const val INITIAL_WIDTH = 0.6f
            private const val MIN_WIDTH = 0.25f

            // Drawing speed (in dp per second) at which a stroke is thinnest.
            private const val FASTEST_SPEED_DP_PER_SECOND = 1800f

            // Time constant with which the average speed follows the drawing speed.
            private const val SPEED_SMOOTHING_SECONDS = 0.008f

            // Used until the first event gives the real interval.
            private const val DEFAULT_SAMPLE_INTERVAL_SECONDS = 1f / 120f

            // Distance (in dp) the finger has to travel for the width to cover most of the way to the width
            // its speed asks for. Measuring in distance rather than in samples keeps a resting finger, which
            // still reports tiny movements, from swelling the stroke into a blob. Slowing down widens the
            // stroke much more gently than speeding up thins it, otherwise the slowdown before the finger
            // lifts leaves a bulge at the end of the stroke.
            private const val THINNING_DISTANCE_DP = 15f
            private const val WIDENING_DISTANCE_DP = 60f
        }
    }

    /**
     * The latest stroke radii in a ring buffer: the tapered tip may not start wider than the thinnest of them.
     */
    private class RecentRadii(private val capacity: Int) {
        private val radii = FloatArray(capacity)
        private var count = 0
        private var next = 0

        fun add(radius: Float) {
            radii[next] = radius
            next = (next + 1) % capacity
            count = minOf(count + 1, capacity)
        }

        fun clear() {
            count = 0
        }

        /** The thinnest recent radius, or [fallback] when it is thinner or nothing was recorded yet. */
        fun thinnest(fallback: Float): Float {
            var thinnest = fallback
            for (i in 0 until count) {
                thinnest = minOf(thinnest, radii[i])
            }
            return thinnest
        }
    }

    private companion object {
        val FADE_MINS = TimeUnit.MINUTES.toMillis(3) // about how long a drawing should last
        val ZEN_RATE = TimeUnit.SECONDS.toMillis(2)  // how often to apply the fade
        val ZEN_FADE = maxOf(1f, ZEN_RATE / FADE_MINS * 255f)

        val FADE_TO_WHITE = colorOffsetFilter(ZEN_FADE)
        val FADE_TO_BLACK = colorOffsetFilter(-ZEN_FADE)
        val INVERT = ColorMatrixColorFilter(
            ColorMatrix(
                floatArrayOf(
                    -1f, 0f, 0f, 0f, 255f,
                    0f, -1f, 0f, 0f, 255f,
                    0f, 0f, -1f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )

        // A finger stroke ends with a tapered tip that keeps moving in the last direction for this many
        // seconds at the speed of the stroke, so the tip is as long as the stroke was fast.
        const val TAPER_DURATION_SECONDS = 0.011f

        // A tip shorter than this many stroke radii is not worth drawing: the stroke keeps its round end.
        const val TAPER_MIN_LENGTH_RATIO = 1f

        // Number of latest stroke radii the tapered tip may not exceed (the length of the spot filter).
        const val TAPER_RADIUS_WINDOW = 10

        // Lower bound for the time between two samples, so events sharing a timestamp cannot give an
        // infinite speed.
        const val MIN_SAMPLE_INTERVAL_SECONDS = 0.0005f

        fun colorOffsetFilter(offset: Float) = ColorMatrixColorFilter(
            ColorMatrix(
                floatArrayOf(
                    1f, 0f, 0f, 0f, offset,
                    0f, 1f, 0f, 0f, offset,
                    0f, 0f, 1f, 0f, offset,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }
}
