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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceStyle

/** Starting offsets and sizes of the entrance styles. */
internal object EntranceConstants {
    /** How far below its place a [EntranceStyle.Slide] element starts. */
    val SLIDE_DISTANCE: Dp = 32.dp

    /** The size a [EntranceStyle.Slide] element starts at, as it rises. */
    const val SLIDE_INITIAL_SCALE: Float = 0.98f

    /** The size a [EntranceStyle.Scale] element starts at. */
    const val SCALE_INITIAL_SCALE: Float = 0.92f
}
