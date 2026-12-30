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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.grid.GroupedGrid

/** The colors a [GroupedGrid] falls back to when a caller does not choose its own. */
object GroupedGridDefaults {

    /** Grid colors, overridable one at a time. */
    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
        iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
        subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    ): GroupedGridColors = GroupedGridColors(
        containerColor = containerColor,
        contentColor = contentColor,
        iconContainerColor = iconContainerColor,
        iconContentColor = iconContentColor,
        subtitleColor = subtitleColor,
    )
}
