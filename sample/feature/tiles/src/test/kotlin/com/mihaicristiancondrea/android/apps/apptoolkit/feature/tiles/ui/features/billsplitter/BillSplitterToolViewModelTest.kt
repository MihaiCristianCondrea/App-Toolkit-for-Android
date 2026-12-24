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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.SplitBillUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.contracts.BillSplitterToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class BillSplitterToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    @Test
    fun `bill splitter recalculates clears invalid results and recovers`() {
        val viewModel = BillSplitterToolViewModel(SplitBillUseCase(), FakeTelemetryRepository(), savedStateHandle = SavedStateHandle())
        viewModel.onEvent(BillSplitterToolEvent.BillChanged("100"))
        viewModel.onEvent(BillSplitterToolEvent.PeopleChanged("2"))
        assertEquals(BigDecimal("57.50"), viewModel.state.value.result?.perPerson)
        viewModel.onEvent(BillSplitterToolEvent.TipSelected(20))
        assertEquals(BigDecimal("60.00"), viewModel.state.value.result?.perPerson)
        viewModel.onEvent(BillSplitterToolEvent.PeopleChanged("0"))
        assertTrue(viewModel.state.value.invalidInput)
        assertNull(viewModel.state.value.result)
        viewModel.onEvent(BillSplitterToolEvent.PeopleChanged("3"))
        assertFalse(viewModel.state.value.invalidInput)
        assertEquals(BigDecimal("40.00"), viewModel.state.value.result?.perPerson)
        viewModel.onEvent(BillSplitterToolEvent.TipSelected(99))
        assertEquals(20, viewModel.state.value.tipPercent)
        viewModel.onEvent(BillSplitterToolEvent.Dismiss)
        assertEquals(BigDecimal("40.00"), viewModel.state.value.result?.perPerson)
    }

    @Test
    fun `people controls recalculate support localized input and stop at bounds`() {
        val viewModel = BillSplitterToolViewModel(SplitBillUseCase(), FakeTelemetryRepository(), savedStateHandle = SavedStateHandle())
        viewModel.onEvent(BillSplitterToolEvent.BillChanged("100"))
        viewModel.onEvent(BillSplitterToolEvent.RemovePerson)
        assertEquals("1", viewModel.state.value.people)
        viewModel.onEvent(BillSplitterToolEvent.AddPerson)
        assertEquals("2", viewModel.state.value.people)
        assertEquals(BigDecimal("57.50"), viewModel.state.value.result?.perPerson)
        viewModel.onEvent(BillSplitterToolEvent.PeopleChanged("٣"))
        viewModel.onEvent(BillSplitterToolEvent.RemovePerson)
        assertEquals("2", viewModel.state.value.people)
        viewModel.onEvent(BillSplitterToolEvent.PeopleChanged(Long.MAX_VALUE.toString()))
        viewModel.onEvent(BillSplitterToolEvent.AddPerson)
        assertEquals(Long.MAX_VALUE.toString(), viewModel.state.value.people)
        for (invalid in listOf("", "0", "-1", "9223372036854775808")) {
            viewModel.onEvent(BillSplitterToolEvent.PeopleChanged(invalid))
            viewModel.onEvent(BillSplitterToolEvent.AddPerson)
            viewModel.onEvent(BillSplitterToolEvent.RemovePerson)
            assertEquals(invalid, viewModel.state.value.people)
        }
    }
}
