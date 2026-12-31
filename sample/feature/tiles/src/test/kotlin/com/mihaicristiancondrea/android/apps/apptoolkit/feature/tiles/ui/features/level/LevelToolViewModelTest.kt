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

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.UpDirection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeSensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ReadLevelUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import kotlin.test.assertTrue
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

    private fun viewModel(savedState: SavedStateHandle = SavedStateHandle()) = LevelToolViewModel(
        repository = sensors,
        readLevel = ReadLevelUseCase(),
        telemetryRepository = telemetryRepository,
        savedStateHandle = savedState,
    )

    @Test
    fun `closing the level stops its sensor`() {
        val viewModel = viewModel()

        viewModel.onEvent(LevelToolEvent.Open)
        viewModel.onEvent(LevelToolEvent.StartSensor)
        sensors.up.tryEmit(UpDirection(x = -0.5f, y = 0f, z = 0.866f))
        assertEquals(30f, viewModel.state.value.reading.side, 0.01f)
        assertTrue(viewModel.state.value.reading.frontLevel)

        viewModel.onEvent(LevelToolEvent.Dismiss)

        assertEquals(0, sensors.subscriptionCount)
    }

    @Test
    fun `the picked unit stays when Android restores the app`() {
        val savedState = SavedStateHandle()

        viewModel(savedState).onEvent(LevelToolEvent.UnitSelected(unit = LevelUnit.Imperial))

        assertEquals(LevelUnit.Imperial, viewModel(savedState).state.value.unit)
        assertEquals(LevelUnit.Degrees, viewModel().state.value.unit)
    }
}
