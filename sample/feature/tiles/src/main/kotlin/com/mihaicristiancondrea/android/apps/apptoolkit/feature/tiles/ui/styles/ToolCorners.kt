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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size

@Composable
internal fun toolCorners(index: Int, size: Int, top: Boolean = true, bottom: Boolean = true): Shape {
    val outer = MaterialTheme.shapes.extraLarge
    val inner = MaterialTheme.shapes.small
    return RoundedCornerShape(
        topStart = if (top && index == 0) outer.topStart else inner.topStart,
        topEnd = if (top && index == size - 1) outer.topEnd else inner.topEnd,
        bottomStart = if (bottom && index == 0) outer.bottomStart else inner.bottomStart,
        bottomEnd = if (bottom && index == size - 1) outer.bottomEnd else inner.bottomEnd,
    )
}
