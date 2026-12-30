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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit

/** What the Bubble Level tool asks its ViewModel to do. */
sealed interface LevelToolEvent {
    /** The tool's sheet opened. */
    data object Open : LevelToolEvent

    /** The app came to the foreground with the sheet open. */
    data object StartSensor : LevelToolEvent

    /** The app left the foreground, or the sheet is closing. */
    data object StopSensor : LevelToolEvent

    data class UnitSelected(val unit: LevelUnit) : LevelToolEvent

    /** The tool's sheet closed. */
    data object Dismiss : LevelToolEvent
}
