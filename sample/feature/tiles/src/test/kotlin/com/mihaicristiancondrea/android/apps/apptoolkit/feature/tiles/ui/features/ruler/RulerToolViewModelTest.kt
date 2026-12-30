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

        viewModel.onEvent(RulerToolEvent.MarkerMoved(RulerUnits.Metric, position = 1.4f))
        assertEquals(1f, viewModel.state.value.metric.marker)

        viewModel.onEvent(RulerToolEvent.RangeChanged(RulerUnits.Metric, start = -0.2f, end = 1.5f))
        assertEquals(0f, viewModel.state.value.metric.start)
        assertEquals(1f, viewModel.state.value.metric.end)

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

    @Test
    fun `each scale has lines of its own until they are synced to the one moved last`() {
        val viewModel = viewModel()
        viewModel.onEvent(RulerToolEvent.MarkerMoved(RulerUnits.Metric, position = 0.2f))
        viewModel.onEvent(RulerToolEvent.MarkerMoved(RulerUnits.Imperial, position = 0.7f))
        assertEquals(0.2f, viewModel.state.value.to(RulerUnits.Metric))
        assertEquals(0.7f, viewModel.state.value.to(RulerUnits.Imperial))

        viewModel.onEvent(RulerToolEvent.SyncedChanged(synced = true))
        assertEquals(0.7f, viewModel.state.value.to(RulerUnits.Metric))
        viewModel.onEvent(RulerToolEvent.MarkerMoved(RulerUnits.Imperial, position = 0.4f))
        assertEquals(0.4f, viewModel.state.value.to(RulerUnits.Metric))
        assertEquals(0.4f, viewModel.state.value.to(RulerUnits.Imperial))

        viewModel.onEvent(RulerToolEvent.SyncedChanged(synced = false))
        viewModel.onEvent(RulerToolEvent.MarkerMoved(RulerUnits.Metric, position = 0.9f))
        assertEquals(0.4f, viewModel.state.value.to(RulerUnits.Imperial))
    }

    @Test
    fun `a scale on its own keeps its range in place when its unit changes`() {
        val viewModel = viewModel()
        viewModel.onEvent(RulerToolEvent.AdvancedChanged(advanced = true))
        viewModel.onEvent(RulerToolEvent.RangeChanged(RulerUnits.Metric, start = 0.1f, end = 0.6f))
        viewModel.onEvent(RulerToolEvent.UnitsSelected(RulerUnits.Imperial))
        assertEquals(0.35f, viewModel.state.value.to(RulerUnits.Imperial))

        viewModel.onEvent(RulerToolEvent.UnitsSelected(RulerUnits.Metric))
        viewModel.onEvent(RulerToolEvent.RangeChanged(RulerUnits.Metric, start = 0.1f, end = 0.6f))
        viewModel.onEvent(RulerToolEvent.UnitsSelected(RulerUnits.Imperial))
        assertEquals(0.1f, viewModel.state.value.from(RulerUnits.Imperial))
        assertEquals(0.6f, viewModel.state.value.to(RulerUnits.Imperial))
    }

    @Test
    fun `the simple ruler shows the real scales whatever the advanced one is set to`() {
        val viewModel = viewModel()
        viewModel.onEvent(RulerToolEvent.UnitsSelected(RulerUnits.Imperial))
        viewModel.onEvent(RulerToolEvent.CountFromEndChanged(countFromEnd = true))
        viewModel.onEvent(RulerToolEvent.ScaleChanged(scale = 1.5f))
        assertEquals(RulerSettings(), viewModel.state.value.shown)
        assertEquals(1f, viewModel.state.value.shownScale)

        viewModel.onEvent(RulerToolEvent.AdvancedChanged(advanced = true))
        assertEquals(viewModel.state.value.settings, viewModel.state.value.shown)
        assertEquals(1.5f, viewModel.state.value.shownScale)
    }

    private fun viewModel() = RulerToolViewModel(
        repository = DefaultRulerRepository(preferences = FakeToolkitTilesPreferencesDataSource()),
        telemetryRepository = FakeTelemetryRepository(),
        savedStateHandle = SavedStateHandle(),
    )
}
