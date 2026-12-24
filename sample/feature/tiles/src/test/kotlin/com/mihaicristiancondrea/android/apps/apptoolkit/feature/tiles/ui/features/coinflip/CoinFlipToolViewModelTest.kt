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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.contracts.CoinFlipToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.models.CoinSide
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class CoinFlipToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    @Test
    fun `coin flip publishes a new request and retains the outcome on dismiss`() {
        val viewModel = CoinFlipToolViewModel(telemetryRepository = FakeTelemetryRepository(), savedStateHandle = SavedStateHandle())

        viewModel.onEvent(CoinFlipToolEvent.Flip)
        assertEquals(1, viewModel.state.value.request)

        viewModel.onEvent(CoinFlipToolEvent.Dismiss)
        assertEquals(1, viewModel.state.value.request)
        assertTrue(viewModel.state.value.side in CoinSide.entries)
        assertTrue(viewModel.messages.value.isEmpty())
    }
}
