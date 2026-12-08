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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette

/**
 * One Android system palette as the Material Colors tool shows it: a titled strip of its tones.
 *
 * @property palette The palette the strip shows.
 * @property title Its localized name, such as "Android accent 1".
 * @property colors Its tones, lightest first.
 */
@Immutable
internal data class AndroidColorTable(
    val palette: SystemPalette,
    val title: String,
    val colors: List<AndroidColorData>,
)
