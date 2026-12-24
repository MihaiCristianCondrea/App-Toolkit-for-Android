/*
 * Copyright (©) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.local.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.constants.ShakeDetectorConstants
import kotlin.math.sqrt

/**
 * Reports a deliberate, repeated shake of the device.
 *
 * A shake is counted each time the acceleration rises above [threshold] after settling back
 * towards rest, which is what every direction reversal of a hand shaking the phone produces; a
 * back-and-forth is two. A reading must fall below the midpoint between rest and [threshold]
 * before the next rise counts, so a reading that hovers around [threshold] stays one shake.
 *
 * Three guards separate the gesture from ordinary handling, and all three are needed. A single jolt,
 * which is what putting a phone down on a table produces, is one or two shakes, so the gesture
 * needs [minimumShakes] of them, spread across at least [minimumDurationMillis], within a rolling
 * window that forgets a half-finished gesture. [cooldownMillis] then keeps one gesture from
 * reporting several times as it decays.
 *
 * The defaults ask for about three firm back-and-forth shakes over most of a second, so the sheet
 * never opens from a phone being handled, pocketed or put down; they are constructor parameters so
 * they can be tuned against real devices without touching this logic.
 *
 * Nothing is registered until [start], and [stop] leaves no listener behind. The detector reads
 * acceleration only, which needs no runtime permission.
 *
 * @param sensorManager Platform sensor service, null on a device that does not expose one.
 * @param threshold Acceleration counted as shaking, as a multiple of gravity. Must exceed 1, the
 * resting reading.
 * @param minimumShakes Shakes the gesture needs before it is reported.
 * @param minimumDurationMillis How long the gesture must last before it counts.
 * @param cooldownMillis Quiet period after a reported shake.
 * @param elapsedRealtime Monotonic clock, replaceable in tests.
 * @param onShake Invoked on the main thread, which is where sensor callbacks are delivered.
 */
class ShakeDetector(
    private val sensorManager: SensorManager?,
    private val threshold: Float = ShakeDetectorConstants.DEFAULT_THRESHOLD_G,
    private val minimumShakes: Int = ShakeDetectorConstants.DEFAULT_MINIMUM_SHAKES,
    private val minimumDurationMillis: Long = ShakeDetectorConstants.DEFAULT_MINIMUM_DURATION_MILLIS,
    private val cooldownMillis: Long = ShakeDetectorConstants.DEFAULT_COOLDOWN_MILLIS,
    private val elapsedRealtime: () -> Long = SystemClock::elapsedRealtime,
    private val onShake: () -> Unit,
) : SensorEventListener {

    private val accelerometer: Sensor? by lazy {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    /** Below this the device has settled enough for the next rise to count as a new shake. */
    private val releaseLevel: Float = (threshold + ShakeDetectorConstants.REST_G) / 2f

    private var listening: Boolean = false
    private var aboveThreshold: Boolean = false
    private var shakingSince: Long = ShakeDetectorConstants.NO_TIMESTAMP
    private var shakes: Int = 0
    private var lastShakeAt: Long = ShakeDetectorConstants.NO_TIMESTAMP

    /**
     * Registers for accelerometer updates.
     *
     * Returns false when there is nothing to listen to, so a caller can tell a device without an
     * accelerometer from one that simply has not been shaken yet. Calling it while already
     * listening does nothing.
     */
    fun start(): Boolean {
        if (listening) return true

        val sensor: Sensor = accelerometer ?: return false
        val registered: Boolean = sensorManager?.registerListener(
            this,
            sensor,
            SensorManager.SENSOR_DELAY_GAME,
        ) == true

        if (registered) {
            listening = true
            aboveThreshold = false
            resetGesture()
        }
        return registered
    }

    /**
     * Unregisters the listener.
     *
     * Sensors keep drawing power for as long as anything is listening, so this is called as soon as
     * the reporter has no activity to open over, not when the process ends.
     */
    fun stop() {
        if (!listening) return
        sensorManager?.unregisterListener(this)
        listening = false
        aboveThreshold = false
        resetGesture()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        if (event.values.size < ShakeDetectorConstants.AXIS_COUNT) return

        val x: Float = event.values[0]
        val y: Float = event.values[1]
        val z: Float = event.values[2]

        onAcceleration(
            gForce = sqrt(x = (x * x) + (y * y) + (z * z)) / SensorManager.GRAVITY_EARTH,
            now = elapsedRealtime(),
        )
    }

    /**
     * The gesture decision, separated from the sensor that feeds it.
     *
     * `SensorEvent` cannot be constructed outside the framework, so the thresholds could otherwise
     * only be exercised on a device. This is the seam the tests drive; production code reaches it
     * through [onSensorChanged].
     */
    internal fun onAcceleration(gForce: Float, now: Long) {
        if (!gForce.isFinite()) return
        if (gForce < releaseLevel) {
            aboveThreshold = false
            return
        }
        if ((gForce < threshold) || aboveThreshold) return
        aboveThreshold = true

        if ((shakingSince == ShakeDetectorConstants.NO_TIMESTAMP) || ((now - shakingSince) > ShakeDetectorConstants.GESTURE_WINDOW_MILLIS)) {
            shakingSince = now
            shakes = 1
            return
        }

        shakes++

        val sustained: Boolean =
            ((now - shakingSince) >= minimumDurationMillis) && (shakes >= minimumShakes)
        if (!sustained) return

        val cooling: Boolean =
            (lastShakeAt != ShakeDetectorConstants.NO_TIMESTAMP) && ((now - lastShakeAt) < cooldownMillis)
        resetGesture()
        if (cooling) return

        lastShakeAt = now
        onShake()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun resetGesture() {
        shakingSince = ShakeDetectorConstants.NO_TIMESTAMP
        shakes = 0
    }
}
