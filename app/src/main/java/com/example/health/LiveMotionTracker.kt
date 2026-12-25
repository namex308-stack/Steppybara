package com.example.health

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import com.example.core.MotionActivityState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

/**
 * Pure Kotlin cadence analyzer that converts 3-axis accelerometer samples into
 * STILL / WALKING / RUNNING states using a standard gravity high-pass filter and
 * a rolling step-peak window. Zero Android permissions required.
 */
class MotionCadenceAnalyzer(
    private val walkPeakThreshold: Float = 2.0f,
    private val minWalkCadenceStepsPerSec: Float = 0.95f,
    private val runCadenceStepsPerSec: Float = 2.25f,
    private val highImpactCadenceFloor: Float = 1.90f,
    private val highImpactAmplitude: Float = 5.2f,
    private val minPeakIntervalMs: Long = 210L,
    private val peakWindowMs: Long = 2600L,
    private val stillTimeoutMs: Long = 1800L,
    private val minWalkPeaks: Int = 3,
    private val minRunPeaks: Int = 4,
    private val gravityAlpha: Float = 0.85f
) {
    private data class StepPeak(val timestampMs: Long, val magnitude: Float)

    private var gravityInitialized = false
    private val gravity = FloatArray(3)
    private val recentPeaks = ArrayDeque<StepPeak>()
    private var lastPeakTimestampMs = Long.MIN_VALUE

    fun reset() {
        gravityInitialized = false
        gravity.fill(0f)
        recentPeaks.clear()
        lastPeakTimestampMs = Long.MIN_VALUE
    }

    fun onAccelerometerSample(x: Float, y: Float, z: Float, timestampMs: Long): MotionActivityState {
        if (!gravityInitialized) {
            gravity[0] = x
            gravity[1] = y
            gravity[2] = z
            gravityInitialized = true
            return currentState(timestampMs)
        }

        // Handle out-of-order or rewound timestamps safely
        if (lastPeakTimestampMs != Long.MIN_VALUE && timestampMs < lastPeakTimestampMs) {
            recentPeaks.clear()
            lastPeakTimestampMs = Long.MIN_VALUE
        }

        // Low-pass gravity isolation (alpha = 0.85 tuned for ~16 Hz UI sampling)
        gravity[0] = gravityAlpha * gravity[0] + (1f - gravityAlpha) * x
        gravity[1] = gravityAlpha * gravity[1] + (1f - gravityAlpha) * y
        gravity[2] = gravityAlpha * gravity[2] + (1f - gravityAlpha) * z

        val lx = x - gravity[0]
        val ly = y - gravity[1]
        val lz = z - gravity[2]
        val linearMagnitude = sqrt(lx * lx + ly * ly + lz * lz)

        if (linearMagnitude >= walkPeakThreshold &&
            (lastPeakTimestampMs == Long.MIN_VALUE || timestampMs - lastPeakTimestampMs >= minPeakIntervalMs)
        ) {
            lastPeakTimestampMs = timestampMs
            recentPeaks.addLast(StepPeak(timestampMs, linearMagnitude))
        }

        return currentState(timestampMs)
    }

    fun currentState(nowMs: Long): MotionActivityState {
        while (recentPeaks.isNotEmpty()) {
            val age = nowMs - recentPeaks.first().timestampMs
            if (age < 0L || age > peakWindowMs) {
                recentPeaks.removeFirst()
            } else {
                break
            }
        }

        val last = recentPeaks.lastOrNull() ?: return MotionActivityState.STILL
        val idleMs = nowMs - last.timestampMs
        if (idleMs < 0L || idleMs > stillTimeoutMs) {
            return MotionActivityState.STILL
        }
        if (recentPeaks.size < minWalkPeaks) {
            return MotionActivityState.STILL
        }

        val spanMs = (last.timestampMs - recentPeaks.first().timestampMs).coerceAtLeast(1L)
        val stepsPerSecond = ((recentPeaks.size - 1) * 1000f) / spanMs.toFloat()
        if (stepsPerSecond < minWalkCadenceStepsPerSec) {
            return MotionActivityState.STILL
        }
        val avgAmplitude = recentPeaks.map { it.magnitude }.average().toFloat()

        return when {
            recentPeaks.size >= minRunPeaks && stepsPerSecond >= runCadenceStepsPerSec ->
                MotionActivityState.RUNNING
            recentPeaks.size >= minRunPeaks &&
                stepsPerSecond >= highImpactCadenceFloor &&
                avgAmplitude >= highImpactAmplitude ->
                MotionActivityState.RUNNING
            else -> MotionActivityState.WALKING
        }
    }
}

/**
 * Foreground-only accelerometer listener using zero dangerous permissions.
 * Registered on ON_RESUME and cleanly unregistered on ON_PAUSE.
 */
class LiveMotionTracker(
    context: Context,
    private val scope: CoroutineScope,
    private val onMotionChanged: (MotionActivityState) -> Unit
) {
    private val sensorManager: SensorManager? = context.getSystemService(SensorManager::class.java)
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val analyzer = MotionCadenceAnalyzer()
    private val lock = Any()

    private var isListening = false
    private var lastEmitted = MotionActivityState.STILL
    private var timeoutJob: Job? = null

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val values = event.values
            if (values.size < 3) return
            val next = synchronized(lock) {
                analyzer.onAccelerometerSample(
                    x = values[0],
                    y = values[1],
                    z = values[2],
                    timestampMs = SystemClock.elapsedRealtime()
                )
            }
            emitIfChanged(next)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun start() {
        if (isListening) return
        val manager = sensorManager
        val sensor = accelerometer
        if (manager == null || sensor == null) {
            emitIfChanged(MotionActivityState.STILL)
            return
        }

        synchronized(lock) {
            analyzer.reset()
        }
        isListening = manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        if (!isListening) {
            emitIfChanged(MotionActivityState.STILL)
            return
        }

        timeoutJob?.cancel()
        timeoutJob = scope.launch {
            while (isActive && isListening) {
                delay(450L)
                val timedState = synchronized(lock) {
                    analyzer.currentState(SystemClock.elapsedRealtime())
                }
                emitIfChanged(timedState)
            }
        }
    }

    fun stop() {
        timeoutJob?.cancel()
        timeoutJob = null
        if (isListening) {
            sensorManager?.unregisterListener(listener)
            isListening = false
        }
        synchronized(lock) {
            analyzer.reset()
        }
        emitIfChanged(MotionActivityState.STILL)
    }

    private fun emitIfChanged(next: MotionActivityState) {
        synchronized(lock) {
            if (next != lastEmitted) {
                lastEmitted = next
                onMotionChanged(next)
            }
        }
    }
}
