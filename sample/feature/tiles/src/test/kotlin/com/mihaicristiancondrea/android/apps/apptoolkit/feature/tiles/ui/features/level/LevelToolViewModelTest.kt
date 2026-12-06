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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeSensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class LevelToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    private val telemetryRepository = FakeTelemetryRepository()
    private val sensors = FakeSensorRepository()

    @Test
    fun `closing the level stops its sensor`() {
        val viewModel = LevelToolViewModel(
            repository = sensors,
            telemetryRepository = telemetryRepository,
        )

        viewModel.onEvent(LevelToolEvent.Open)
        viewModel.onEvent(LevelToolEvent.StartSensor)
        sensors.orientation.tryEmit(12f to -4f)
        assertEquals(12f, viewModel.state.value.pitch)
        assertEquals(-4f, viewModel.state.value.roll)

        viewModel.onEvent(LevelToolEvent.Dismiss)

        assertEquals(0, sensors.subscriptionCount)
    }
}
