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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.mappers.azimuthDegrees
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.mappers.gravityTiltDegrees
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.mappers.tiltDegrees
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.validators.isFiniteReading
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn

/** Converts Android sensor callbacks into the compass and level streams used by the tools. */
class AndroidSensorRepository(
    context: Context,
    private val dispatchers: DispatcherProvider,
) : SensorRepository {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val display: Display? =
        (context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager).getDisplay(Display.DEFAULT_DISPLAY)

    override fun getCompassAzimuth(): Flow<Float> = orientationReadings(
        needsMagnetometer = true,
        read = { orientation -> azimuthDegrees(radians = orientation[0]) },
    )

    override fun getLevelOrientation(): Flow<Pair<Float, Float>> = orientationReadings(
        needsMagnetometer = false,
        read = { orientation -> tiltDegrees(pitchRadians = orientation[1], rollRadians = orientation[2]) },
        readGravity = ::gravityTiltDegrees,
    )

    /**
     * What [read] makes of every orientation the phone reports, turned to the way the screen is held.
     * [read] gets azimuth, pitch and roll in radians, and leaves a reading out by returning null.
     *
     * The rotation vector sensor is used where there is one, and the accelerometer with the
     * magnetometer otherwise. While there is no magnetometer reading, [readGravity] may answer from
     * the accelerometer alone. The stream ends at once on a phone without the sensors it needs.
     *
     * A reading with NaN or infinity in it has no direction, and would spread NaN through every
     * angle computed from it, so it is skipped.
     */
    private fun <T : Any> orientationReadings(
        needsMagnetometer: Boolean,
        read: (orientation: FloatArray) -> T?,
        readGravity: (gravity: FloatArray) -> T? = { null },
    ): Flow<T> = callbackFlow {
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasGeomagnetic = false

        fun sendOrientation() {
            remapRotationMatrix(rotationMatrix, display?.rotation ?: Surface.ROTATION_0, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            read(orientation)?.let { trySend(it) }
        }

        fun sendFromGravity() {
            when {
                !hasGravity -> Unit
                !hasGeomagnetic -> readGravity(gravity)?.let { trySend(it) }
                SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic) -> sendOrientation()
            }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (!event.values.isFiniteReading()) return
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        sendOrientation()
                    }

                    Sensor.TYPE_ACCELEROMETER -> {
                        event.values.copyInto(gravity, endIndex = gravity.size)
                        hasGravity = true
                        sendFromGravity()
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        event.values.copyInto(geomagnetic, endIndex = geomagnetic.size)
                        hasGeomagnetic = true
                        sendFromGravity()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val sensors: List<Sensor> = when {
            rotationSensor != null -> listOf(rotationSensor)
            accelerometer == null || (needsMagnetometer && magnetometer == null) -> emptyList()
            else -> listOfNotNull(accelerometer, magnetometer)
        }

        sensors.forEach { sensor ->
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (sensors.isEmpty()) close()

        awaitClose { sensorManager.unregisterListener(listener) }
    }.flowOn(dispatchers.default)

    private fun remapRotationMatrix(
        rotationMatrix: FloatArray,
        displayRotation: Int,
        remappedMatrix: FloatArray,
    ) {
        val axisX = SensorManager.AXIS_X
        val axisY = SensorManager.AXIS_Y
        val (newX, newY) = when (displayRotation) {
            Surface.ROTATION_90 -> Pair(axisY, SensorManager.AXIS_MINUS_X)
            Surface.ROTATION_180 -> Pair(
                SensorManager.AXIS_MINUS_X,
                SensorManager.AXIS_MINUS_Y,
            )

            Surface.ROTATION_270 -> Pair(SensorManager.AXIS_MINUS_Y, axisX)
            else -> Pair(axisX, axisY)
        }
        SensorManager.remapCoordinateSystem(rotationMatrix, newX, newY, remappedMatrix)
    }
}
