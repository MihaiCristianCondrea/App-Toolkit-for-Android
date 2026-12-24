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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.contracts.RandomNumberToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class RandomNumberToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    @Test
    fun `presets replace invalid ranges and clear generated results`() {
        val viewModel = RandomNumberToolViewModel(FakeTelemetryRepository(), Random(42), savedStateHandle = SavedStateHandle())
        for (maximum in listOf(2L, 6L, 10L, 100L)) {
            viewModel.onEvent(RandomNumberToolEvent.MinimumChanged("invalid"))
            viewModel.onEvent(RandomNumberToolEvent.PresetSelected(maximum))
            assertEquals("1", viewModel.state.value.minimum)
            assertEquals(maximum.toString(), viewModel.state.value.maximum)
            assertFalse(viewModel.state.value.invalidInput)
            assertNull(viewModel.state.value.result)
            viewModel.onEvent(RandomNumberToolEvent.Generate)
            assertTrue(assertNotNull(viewModel.state.value.result) in 1..maximum)
            viewModel.onEvent(RandomNumberToolEvent.PresetSelected(maximum))
            assertNull(viewModel.state.value.result)
        }
        val before = viewModel.state.value
        viewModel.onEvent(RandomNumberToolEvent.PresetSelected(Long.MAX_VALUE))
        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `random picker includes both bounds and clears results when edited`() {
        val viewModel = RandomNumberToolViewModel(FakeTelemetryRepository(), Random(42), savedStateHandle = SavedStateHandle())
        viewModel.onEvent(RandomNumberToolEvent.MinimumChanged("0"))
        viewModel.onEvent(RandomNumberToolEvent.MaximumChanged("1"))
        val results = mutableSetOf<Long>()
        repeat(100) {
            viewModel.onEvent(RandomNumberToolEvent.Generate)
            results.add(assertNotNull(viewModel.state.value.result))
        }
        assertEquals(setOf(0L, 1L), results)
        viewModel.onEvent(RandomNumberToolEvent.MinimumChanged("2"))
        assertTrue(viewModel.state.value.invalidInput)
        assertNull(viewModel.state.value.result)
        viewModel.onEvent(RandomNumberToolEvent.Generate)
        assertNull(viewModel.state.value.result)
        viewModel.onEvent(RandomNumberToolEvent.MaximumChanged("2"))
        viewModel.onEvent(RandomNumberToolEvent.Generate)
        assertEquals(2L, viewModel.state.value.result)
        viewModel.onEvent(RandomNumberToolEvent.Dismiss)
        assertEquals(2L, viewModel.state.value.result)
    }

    @Test
    fun `random picker supports signed Long bounds without overflowing`() {
        val viewModel = RandomNumberToolViewModel(FakeTelemetryRepository(), Random(1), savedStateHandle = SavedStateHandle())
        viewModel.onEvent(RandomNumberToolEvent.MinimumChanged(Long.MAX_VALUE.toString()))
        viewModel.onEvent(RandomNumberToolEvent.MaximumChanged(Long.MAX_VALUE.toString()))
        viewModel.onEvent(RandomNumberToolEvent.Generate)
        assertEquals(Long.MAX_VALUE, viewModel.state.value.result)
        viewModel.onEvent(RandomNumberToolEvent.MinimumChanged(Long.MIN_VALUE.toString()))
        viewModel.onEvent(RandomNumberToolEvent.Generate)
        assertNotNull(viewModel.state.value.result)
        assertFalse(viewModel.state.value.invalidInput)
        viewModel.onEvent(RandomNumberToolEvent.MaximumChanged("9223372036854775808"))
        assertTrue(viewModel.state.value.invalidInput)
        assertNull(viewModel.state.value.result)
        viewModel.onEvent(RandomNumberToolEvent.MaximumChanged("1.5"))
        assertTrue(viewModel.state.value.invalidInput)
        viewModel.onEvent(RandomNumberToolEvent.MinimumChanged("١"))
        viewModel.onEvent(RandomNumberToolEvent.MaximumChanged("١"))
        viewModel.onEvent(RandomNumberToolEvent.Generate)
        assertEquals(1L, viewModel.state.value.result)
    }
}
