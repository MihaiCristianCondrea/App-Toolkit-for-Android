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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models

/** Typed result of asking the platform to add a tile to Quick Settings. */
sealed interface TileRequestResult {
    /** System UI added the tile identified by [componentName] to Quick Settings. */
    data class Added(val componentName: String) : TileRequestResult

    /** System UI reported that [componentName] is already in Quick Settings. */
    data class AlreadyAdded(val componentName: String) : TileRequestResult

    /** The user declined or dismissed the system add-tile prompt. */
    data object Declined : TileRequestResult

    /** The platform could not complete the add-tile request. */
    data object Failed : TileRequestResult

    /** This Android version does not support programmatic add-tile requests. */
    data object Unsupported : TileRequestResult

    /** No registered Quick Settings tile matches the requested key. */
    data object Unavailable : TileRequestResult
}
