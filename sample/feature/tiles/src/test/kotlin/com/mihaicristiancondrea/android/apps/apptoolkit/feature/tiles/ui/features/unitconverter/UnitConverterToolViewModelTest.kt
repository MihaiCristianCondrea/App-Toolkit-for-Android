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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ConversionCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ConversionUnit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ConvertUnitUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.contracts.UnitConverterToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class UnitConverterToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    @Test
    fun `unit converter view model updates bidirectionally and preserves inputs on dismiss`() {
        val viewModel = UnitConverterToolViewModel(
            convertUnit = ConvertUnitUseCase(),
            telemetryRepository = FakeTelemetryRepository(),
            savedStateHandle = SavedStateHandle(),
        )

        viewModel.onEvent(UnitConverterToolEvent.CategorySelected(ConversionCategory.Temperature))
        assertEquals(ConversionCategory.Temperature, viewModel.state.value.category)
        assertEquals(ConversionUnit.Celsius, viewModel.state.value.from)
        assertEquals(ConversionUnit.Fahrenheit, viewModel.state.value.to)

        viewModel.onEvent(UnitConverterToolEvent.InputChanged(input = "100", left = true))
        assertEquals("212", viewModel.state.value.right)
        assertFalse(viewModel.state.value.invalidInput)

        viewModel.onEvent(UnitConverterToolEvent.InputChanged(input = "32", left = false))
        assertEquals("0", viewModel.state.value.left)

        viewModel.onEvent(UnitConverterToolEvent.InputChanged(input = "-500", left = true))
        assertTrue(viewModel.state.value.invalidInput)

        viewModel.onEvent(UnitConverterToolEvent.Dismiss)
        assertEquals("-500", viewModel.state.value.left)
        assertTrue(viewModel.state.value.invalidInput)
    }
}
