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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.DigitCount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.CountDigitsUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.constants.DigitCounterToolConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.contracts.DigitCounterToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class DigitCounterToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    private val telemetry = FakeTelemetryRepository()

    private fun viewModel(savedState: SavedStateHandle = SavedStateHandle()) = DigitCounterToolViewModel(
        countDigits = CountDigitsUseCase(),
        telemetryRepository = telemetry,
        savedStateHandle = savedState,
    )

    @Test
    fun `every change is counted, and clearing the text starts over`() {
        val viewModel = viewModel()

        viewModel.onEvent(DigitCounterToolEvent.TextChanged(text = "Room 12"))
        assertEquals("Room 12", viewModel.state.value.text)
        assertEquals(2, viewModel.state.value.digits.total)

        viewModel.onEvent(DigitCounterToolEvent.TextChanged(text = ""))
        assertEquals(DigitCount(), viewModel.state.value.digits)
    }

    @Test
    fun `the text stays when the sheet closes and when Android restores the app`() {
        val savedState = SavedStateHandle()
        val viewModel = viewModel(savedState = savedState)

        viewModel.onEvent(DigitCounterToolEvent.TextChanged(text = "42"))
        viewModel.onEvent(DigitCounterToolEvent.Dismiss)
        assertEquals("42", viewModel.state.value.text)

        val restored = viewModel(savedState = savedState).state.value
        assertEquals("42", restored.text)
        assertEquals(2, restored.digits.total)
    }

    @Test
    fun `a text too long to save is still counted`() {
        val savedState = SavedStateHandle()
        val viewModel = viewModel(savedState = savedState)
        val length = DigitCounterToolConstants.MAX_SAVED_TEXT_LENGTH + 1

        viewModel.onEvent(DigitCounterToolEvent.TextChanged(text = "7"))
        viewModel.onEvent(DigitCounterToolEvent.TextChanged(text = "7".repeat(n = length)))

        assertEquals(length, viewModel.state.value.digits.total)
        assertEquals("", viewModel(savedState = savedState).state.value.text)
    }
}
