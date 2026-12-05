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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeSensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.contracts.CompassToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class CompassToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    private val telemetryRepository = FakeTelemetryRepository()
    private val sensors = FakeSensorRepository()

    private fun operationErrors(): List<AnalyticsEvent> =
        telemetryRepository.loggedEvents.filter { it.name == "vm_op_error" }

    @Test
    fun `the compass shows readings only while its sensor runs`() {
        val viewModel = CompassToolViewModel(
            repository = sensors,
            telemetryRepository = telemetryRepository,
        )

        viewModel.onEvent(CompassToolEvent.StartSensor)
        sensors.azimuth.tryEmit(90f)
        assertEquals(90f, viewModel.state.value.azimuth)
        assertEquals(1, sensors.subscriptionCount)

        viewModel.onEvent(CompassToolEvent.StopSensor)
        sensors.azimuth.tryEmit(180f)

        assertEquals(0, sensors.subscriptionCount)
        assertEquals(90f, viewModel.state.value.azimuth)
    }

    @Test
    fun `a failing sensor is reported, and starting it again listens again`() {
        val viewModel = CompassToolViewModel(
            repository = sensors,
            telemetryRepository = telemetryRepository,
        )
        sensors.failure = IllegalStateException("sensor")

        viewModel.onEvent(CompassToolEvent.StartSensor)

        val error: AnalyticsEvent = operationErrors().single()
        assertEquals(AnalyticsValue.Str("observeAzimuth"), error.params["action"])
        assertEquals(AnalyticsValue.Str("CompassToolViewModel"), error.params["view_model"])
        assertTrue(viewModel.messages.value.isEmpty())

        sensors.failure = null
        viewModel.onEvent(CompassToolEvent.StartSensor)
        sensors.azimuth.tryEmit(45f)

        assertEquals(45f, viewModel.state.value.azimuth)
    }
}
