package com.dede.android_eggs.util

import android.app.Activity
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Display
import android.view.Surface
import androidx.core.content.getSystemService
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// https://developer.android.google.cn/guide/topics/sensors/sensors_position?hl=zh-cn#sensors-pos-orient
@Suppress("MemberVisibilityCanBePrivate")
class OrientationAngleSensor(
    private val context: Context,
    private val owner: LifecycleOwner? = null,
    private val onOrientationAnglesUpdate: OnOrientationAnglesUpdate,
    private val handleDefaultOffset: Boolean = true,
) : SensorEventListener, DefaultLifecycleObserver {

    companion object {
        private const val LOW_PASS_ALPHA = 0.2f
        private const val WARMUP_SAMPLE_COUNT = 5

        fun isSupported(context: Context): Boolean {
            val manager = context.getSystemService<SensorManager>() ?: return false
            if (manager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR) != null ||
                manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null
            ) {
                return true
            }
            return manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null &&
                manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null
        }
    }

    interface OnOrientationAnglesUpdate {
        fun updateOrientationAngles(zAngle: Float, xAngle: Float, yAngle: Float)
    }

    private val sensorManager: SensorManager? = context.getSystemService()
    private val accelerometerReading = FloatArray(3)
    private val magnetometerReading = FloatArray(3)
    private var hasAccelerometerReading = false
    private var hasMagnetometerReading = false

    private val rotationMatrix = FloatArray(9)
    private val remapRotationMatrix = FloatArray(9)
    private var defaultPitch = 0f
    private var defaultRoll = 0f
    private var hasDefaultOrientation = false
    private var warmupSamplesRemaining = WARMUP_SAMPLE_COUNT
    private var displayRotation: Int = Surface.ROTATION_0

    init {
        owner?.lifecycle?.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        displayRotation = context.getRotation()
        resetDefaultOrientationAngles()
    }

    override fun onResume(owner: LifecycleOwner) {
        start()
    }

    override fun onPause(owner: LifecycleOwner) {
        stop()
    }

    fun resetDefaultOrientationAngles() {
        hasDefaultOrientation = false
        warmupSamplesRemaining = WARMUP_SAMPLE_COUNT
    }

    fun start() {
        val manager = sensorManager ?: return
        displayRotation = context.getRotation()

        // Prefer hardware-fused rotation sensors to avoid magnetometer jitter and
        // accelerometer hand-tremor noise; fall back to raw accel + mag only when unavailable.
        val rotationVectorSensor =
            manager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
                ?: manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (rotationVectorSensor != null) {
            manager.registerListener(
                this,
                rotationVectorSensor,
                SensorManager.SENSOR_DELAY_GAME
            )
            return
        }

        manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.also { accelerometer ->
            manager.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
        manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)?.also { magneticField ->
            manager.registerListener(
                this,
                magneticField,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    fun stop() {
        val manager = sensorManager ?: return
        // Don't receive any more updates from any sensor.
        manager.unregisterListener(this)
        hasAccelerometerReading = false
        hasMagnetometerReading = false
    }

    fun destroy() {
        // reset default angles
        onOrientationAnglesUpdate.updateOrientationAngles(0f, 0f, 0f)
        stop()
        owner?.lifecycle?.removeObserver(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_GAME_ROTATION_VECTOR,
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                dispatchOrientationFromRotationMatrix()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                applyLowPassFilter(
                    input = event.values,
                    output = accelerometerReading,
                    initialized = hasAccelerometerReading
                )
                hasAccelerometerReading = true
                updateFallbackOrientationAngles()
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                applyLowPassFilter(
                    input = event.values,
                    output = magnetometerReading,
                    initialized = hasMagnetometerReading
                )
                hasMagnetometerReading = true
                updateFallbackOrientationAngles()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        // Do something here if sensor accuracy changes.
        // You must implement this callback in your code.
    }

    private fun applyLowPassFilter(
        input: FloatArray,
        output: FloatArray,
        initialized: Boolean,
    ) {
        if (!initialized) {
            System.arraycopy(input, 0, output, 0, output.size)
            return
        }
        for (i in output.indices) {
            output[i] += LOW_PASS_ALPHA * (input[i] - output[i])
        }
    }

    // Compute the rotation matrix from accelerometer and magnetometer when no fused sensor exists.
    private fun updateFallbackOrientationAngles() {
        if (!hasAccelerometerReading || !hasMagnetometerReading) return

        val success = SensorManager.getRotationMatrix(
            rotationMatrix,
            null,
            accelerometerReading,
            magnetometerReading
        )
        if (!success) return

        dispatchOrientationFromRotationMatrix()
    }

    private fun dispatchOrientationFromRotationMatrix() {
        // The Angle is converted according to the device orientation.
        var xAxis = SensorManager.AXIS_X
        var yAxis = SensorManager.AXIS_Y
        when (displayRotation) {
            Surface.ROTATION_0 -> {
                // default
            }
            Surface.ROTATION_90 -> {
                xAxis = SensorManager.AXIS_Y
                yAxis = SensorManager.AXIS_MINUS_X
            }
            Surface.ROTATION_180 -> {
                xAxis = SensorManager.AXIS_MINUS_X
                yAxis = SensorManager.AXIS_MINUS_Y
            }
            Surface.ROTATION_270 -> {
                xAxis = SensorManager.AXIS_MINUS_Y
                yAxis = SensorManager.AXIS_X
            }
            else -> throw IllegalArgumentException("Display rotation error: %d".format(displayRotation))
        }
        SensorManager.remapCoordinateSystem(rotationMatrix, xAxis, yAxis, remapRotationMatrix)

        // Extract gravity direction from the remapped rotation matrix so pitch/roll are
        // decoupled from horizontal yaw and remain smooth without gimbal-lock jumps.
        val gx = remapRotationMatrix[6]
        val gy = remapRotationMatrix[7]
        val gz = remapRotationMatrix[8]
        val zAngle = atan2(remapRotationMatrix[1].toDouble(), remapRotationMatrix[4].toDouble()).toFloat()
        val pitch = atan2(-gy.toDouble(), gz.toDouble()).toFloat()
        val roll = asin((-gx).coerceIn(-1f, 1f).toDouble()).toFloat()

        var xAngle = pitch
        var yAngle = roll
        if (handleDefaultOffset) {
            // Skip initial warm-up frames because fused rotation sensors can emit an identity
            // matrix right after registration before converging to the actual device pose.
            if (warmupSamplesRemaining > 0) {
                warmupSamplesRemaining--
                return
            }
            if (!hasDefaultOrientation) {
                defaultPitch = pitch
                defaultRoll = roll
                hasDefaultOrientation = true
            }
            xAngle = normalizeRadians(pitch - defaultPitch)
            yAngle = normalizeRadians(roll - defaultRoll)
        }

        onOrientationAnglesUpdate.updateOrientationAngles(zAngle, xAngle, yAngle)
    }

    private fun normalizeRadians(radians: Float): Float {
        return atan2(sin(radians.toDouble()), cos(radians.toDouble())).toFloat()
    }

    private fun Context.getRotation(): Int {
        var currentDisplay: Display? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            currentDisplay = runCatching { display }.getOrNull()
        }
        if (currentDisplay == null && this is Activity) {
            @Suppress("DEPRECATION")
            currentDisplay = this.windowManager.defaultDisplay
        }
        if (currentDisplay != null) {
            return currentDisplay.rotation
        }
        return Surface.ROTATION_0
    }
}
