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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.CoinFlipTileService
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.CounterTileService
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.DiceRollTileService
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.FlashDimmerTileService
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.models.TileServiceRequest

/** Immutable registry of Quick Settings tiles this app can ask the system to add. */
internal object TileServiceRequests {
    val ALL: Map<String, TileServiceRequest> = mapOf(
        ToolkitTileIds.COIN_FLIP to TileServiceRequest(
            serviceClass = CoinFlipTileService::class.java,
            labelResId = R.string.tile_coin_flip_title,
            iconResId = R.drawable.ic_tile_coin,
        ),
        ToolkitTileIds.COUNTER to TileServiceRequest(
            serviceClass = CounterTileService::class.java,
            labelResId = R.string.tile_counter_title,
            iconResId = R.drawable.ic_tile_counter,
        ),
        ToolkitTileIds.DICE_ROLL to TileServiceRequest(
            serviceClass = DiceRollTileService::class.java,
            labelResId = R.string.tile_dice_roll_title,
            iconResId = R.drawable.ic_tile_dice,
        ),
        ToolkitTileIds.FLASH_DIMMER to TileServiceRequest(
            serviceClass = FlashDimmerTileService::class.java,
            labelResId = R.string.tile_flash_dimmer_title,
            iconResId = R.drawable.ic_tile_flash_dimmer,
        ),
    )

    operator fun get(requestKey: String): TileServiceRequest? = ALL[requestKey]
}
