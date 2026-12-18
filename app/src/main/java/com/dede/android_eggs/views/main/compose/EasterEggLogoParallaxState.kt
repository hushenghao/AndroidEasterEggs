package com.dede.android_eggs.views.main.compose

import android.view.Choreographer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dede.android_eggs.util.OrientationAngleSensor
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

@Stable
interface EasterEggLogoParallaxOffset {
    fun readOffsetFraction(): Offset
}

internal class EasterEggLogoParallaxController :
    EasterEggLogoParallaxOffset,
    OrientationAngleSensor.OnOrientationAnglesUpdate {

    companion object {
        private const val MAX_EFFECTIVE_DEGREES = 45f
        private const val MAX_OFFSET_RATIO = 0.1f
        private const val SMOOTHING_SPEED = 12f
        private const val MAX_FRAME_DELTA_SECONDS = 0.05f
        private const val OFFSET_EPSILON = 0.0005f
        private const val NANOS_PER_SECOND = 1_000_000_000f
    }

    private var offsetXFraction by mutableFloatStateOf(0f)
    private var offsetYFraction by mutableFloatStateOf(0f)

    private var targetXFraction = 0f
    private var targetYFraction = 0f
    private var isInitialized = false
    private var isFrameScheduled = false
    private var lastFrameTimeNanos = 0L

    private val choreographer: Choreographer by lazy(LazyThreadSafetyMode.NONE) {
        Choreographer.getInstance()
    }

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            isFrameScheduled = false

            val dtSeconds = if (lastFrameTimeNanos == 0L) {
                0f
            } else {
                ((frameTimeNanos - lastFrameTimeNanos) / NANOS_PER_SECOND)
                    .coerceIn(0f, MAX_FRAME_DELTA_SECONDS)
            }
            lastFrameTimeNanos = frameTimeNanos

            val dx = targetXFraction - offsetXFraction
            val dy = targetYFraction - offsetYFraction
            if (abs(dx) < OFFSET_EPSILON && abs(dy) < OFFSET_EPSILON) {
                offsetXFraction = targetXFraction
                offsetYFraction = targetYFraction
                lastFrameTimeNanos = 0L
                return
            }

            if (dtSeconds > 0f) {
                val alpha = 1f - exp(-SMOOTHING_SPEED * dtSeconds)
                offsetXFraction += dx * alpha
                offsetYFraction += dy * alpha
            }

            scheduleNextFrame()
        }
    }

    override fun readOffsetFraction(): Offset {
        return Offset(offsetXFraction, offsetYFraction)
    }

    fun pause() {
        if (isFrameScheduled) {
            choreographer.removeFrameCallback(frameCallback)
            isFrameScheduled = false
        }
        lastFrameTimeNanos = 0L
    }

    fun resetToZero() {
        targetXFraction = 0f
        targetYFraction = 0f
        isInitialized = false
        if (abs(offsetXFraction) >= OFFSET_EPSILON || abs(offsetYFraction) >= OFFSET_EPSILON) {
            scheduleNextFrame()
        } else {
            offsetXFraction = 0f
            offsetYFraction = 0f
            pause()
        }
    }

    fun cancel() {
        pause()
        isInitialized = false
    }

    private fun scheduleNextFrame() {
        if (!isFrameScheduled) {
            isFrameScheduled = true
            choreographer.postFrameCallback(frameCallback)
        }
    }

    private fun Float.toUiDegrees(): Float {
        val normalizedRadians = atan2(sin(toDouble()), cos(toDouble()))
        return Math.toDegrees(normalizedRadians)
            .toFloat()
            .coerceIn(-MAX_EFFECTIVE_DEGREES, MAX_EFFECTIVE_DEGREES)
    }

    override fun updateOrientationAngles(zAngle: Float, xAngle: Float, yAngle: Float) {
        val xDegrees = xAngle.toUiDegrees()
        val yDegrees = yAngle.toUiDegrees()
        val nextTargetX = -(yDegrees / MAX_EFFECTIVE_DEGREES) * MAX_OFFSET_RATIO
        val nextTargetY = (xDegrees / MAX_EFFECTIVE_DEGREES) * MAX_OFFSET_RATIO

        targetXFraction = nextTargetX
        targetYFraction = nextTargetY

        if (!isInitialized) {
            isInitialized = true
            offsetXFraction = nextTargetX
            offsetYFraction = nextTargetY
            return
        }

        if (abs(targetXFraction - offsetXFraction) >= OFFSET_EPSILON ||
            abs(targetYFraction - offsetYFraction) >= OFFSET_EPSILON
        ) {
            scheduleNextFrame()
        }
    }
}

@Composable
fun rememberEasterEggLogoParallaxOffset(enabled: Boolean): EasterEggLogoParallaxOffset {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember { EasterEggLogoParallaxController() }

    DisposableEffect(controller) {
        onDispose {
            controller.cancel()
        }
    }

    if (enabled) {
        DisposableEffect(controller, context, lifecycleOwner) {
            val sensor = OrientationAngleSensor(
                context = context,
                onOrientationAnglesUpdate = controller
            )
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> sensor.resetDefaultOrientationAngles()
                    Lifecycle.Event.ON_RESUME -> sensor.start()
                    Lifecycle.Event.ON_PAUSE -> {
                        sensor.stop()
                        controller.pause()
                    }
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                sensor.stop()
                controller.resetToZero()
            }
        }
    }

    return controller
}
