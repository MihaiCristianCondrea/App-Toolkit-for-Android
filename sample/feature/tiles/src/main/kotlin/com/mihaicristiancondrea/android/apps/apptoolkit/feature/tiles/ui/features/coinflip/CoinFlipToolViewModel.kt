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

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.constants.CoinFlipToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.contracts.CoinFlipToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.models.CoinSide
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.states.CoinFlipToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlin.random.Random

/** Flips the Coin Flip tool's coin. Closing the sheet shows heads again. */
class CoinFlipToolViewModel(
    telemetryRepository: TelemetryRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<CoinFlipToolUiState, CoinFlipToolEvent>(
    initialState = CoinFlipToolUiState(side = CoinSide.entries.firstOrNull { it.name == savedStateHandle.get<String>("side") } ?: CoinSide.Heads),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "CoinFlipToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.COIN_FLIP,
        reviewReadiness = reviewReadiness,
    )

    override fun handleEvent(event: CoinFlipToolEvent) {
        when (event) {
            CoinFlipToolEvent.Flip -> flip()
            CoinFlipToolEvent.Dismiss -> dismiss()
        }
    }

    private fun flip() {
        launchReport(action = CoinFlipToolOperationNames.FLIP) {
            val side: CoinSide = if (Random.nextBoolean()) CoinSide.Heads else CoinSide.Tails
            setState { copy(side = side, request = request + 1) }
            savedStateHandle["side"] = side.name
            usage.markUsed()
        }
    }

    private fun dismiss() {
        usage.endSession()
    }
}
