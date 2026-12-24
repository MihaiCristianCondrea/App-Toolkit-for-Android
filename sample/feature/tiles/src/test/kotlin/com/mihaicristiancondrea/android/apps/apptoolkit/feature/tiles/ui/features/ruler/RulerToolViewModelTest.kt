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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.FakeToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultRulerRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class RulerToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    @Test
    fun `ruler view model clamps its reading, range and scale, and saves calibration and set-up`() {
        val preferences = FakeToolkitTilesPreferencesDataSource()
        val repository = DefaultRulerRepository(preferences = preferences)
        val viewModel = RulerToolViewModel(
            repository = repository,
            telemetryRepository = FakeTelemetryRepository(),
            savedStateHandle = SavedStateHandle(),
        )

        viewModel.onEvent(RulerToolEvent.MarkerMoved(position = 1.4f))
        assertEquals(1f, viewModel.state.value.marker)

        viewModel.onEvent(RulerToolEvent.RangeChanged(start = -0.2f, end = 1.5f))
        assertEquals(0f, viewModel.state.value.start)
        assertEquals(1f, viewModel.state.value.end)

        viewModel.onEvent(RulerToolEvent.ScaleChanged(scale = 1.25f))
        viewModel.onEvent(RulerToolEvent.SaveScale)
        assertEquals(1.25f, preferences.rulerScale.value)

        viewModel.onEvent(RulerToolEvent.AdvancedChanged(advanced = true))
        viewModel.onEvent(RulerToolEvent.UnitsSelected(RulerUnits.Imperial))
        viewModel.onEvent(RulerToolEvent.EdgeSelected(RulerEdge.End))
        viewModel.onEvent(RulerToolEvent.CountFromEndChanged(countFromEnd = true))
        viewModel.onEvent(RulerToolEvent.InchDivisionsSelected(divisions = 32))
        viewModel.onEvent(RulerToolEvent.InchDivisionsSelected(divisions = 12))
        val expected = RulerSettings(RulerUnits.Imperial, RulerEdge.End, countFromEnd = true, inchDivisions = 32, advanced = true)
        assertEquals(expected, viewModel.state.value.settings)
        assertEquals(expected, preferences.rulerSettings.value)

        viewModel.onEvent(RulerToolEvent.ScaleChanged(scale = 1.8f))
        viewModel.onEvent(RulerToolEvent.Dismiss)
        assertEquals(1.8f, viewModel.state.value.scale)

        viewModel.onEvent(RulerToolEvent.ResetScale)
        assertEquals(1f, viewModel.state.value.scale)
        assertEquals(1f, preferences.rulerScale.value)
    }
}
