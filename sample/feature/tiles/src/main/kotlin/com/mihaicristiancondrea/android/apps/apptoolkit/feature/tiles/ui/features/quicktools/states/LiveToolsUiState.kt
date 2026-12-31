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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.states

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.LevelReading

/**
 * Snapshot of live sensor and flashlight readings rendered by Quick Tools overview cards.
 *
 * @property heading Compass azimuth in degrees.
 * @property level How the phone lies.
 * @property torch Current flashlight state and hardware dimming capabilities.
 */
@Immutable
data class LiveToolsUiState(
    val heading: Float = 0f,
    val level: LevelReading = LevelReading(),
    val torch: TorchState = TorchState(),
)
