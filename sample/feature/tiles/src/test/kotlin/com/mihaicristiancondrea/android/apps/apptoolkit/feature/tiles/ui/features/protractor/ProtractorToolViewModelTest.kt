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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.contracts.ProtractorToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class ProtractorToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    @Test
    fun `protractor validates angles and retains its angle on dismiss`() {
        val viewModel = ProtractorToolViewModel(FakeTelemetryRepository(), savedStateHandle = SavedStateHandle())
        viewModel.onEvent(ProtractorToolEvent.AngleChanged(45f))
        viewModel.onEvent(ProtractorToolEvent.AngleChanged(Float.NaN))
        assertEquals(45f, viewModel.state.value.angle)
        viewModel.onEvent(ProtractorToolEvent.AngleChanged(200f))
        assertEquals(180f, viewModel.state.value.angle)
        viewModel.onEvent(ProtractorToolEvent.AngleChanged(-10f))
        assertEquals(0f, viewModel.state.value.angle)
        viewModel.onEvent(ProtractorToolEvent.Dismiss)
        assertEquals(0f, viewModel.state.value.angle)
    }

    @Test
    fun `protractor reports use once per opening`() {
        val telemetry = FakeTelemetryRepository()
        val viewModel = ProtractorToolViewModel(telemetry, savedStateHandle = SavedStateHandle())
        viewModel.onEvent(ProtractorToolEvent.AngleChanged(30f))
        viewModel.onEvent(ProtractorToolEvent.AngleChanged(60f))
        assertEquals(1, telemetry.loggedEvents.count { it.name == "tool_used" })
        viewModel.onEvent(ProtractorToolEvent.Dismiss)
        viewModel.onEvent(ProtractorToolEvent.AngleChanged(90f))
        assertEquals(2, telemetry.loggedEvents.count { it.name == "tool_used" })
    }
}
