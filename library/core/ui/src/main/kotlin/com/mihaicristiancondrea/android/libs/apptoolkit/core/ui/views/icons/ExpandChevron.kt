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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.chevronRotation

/**
 * The arrow of a section that opens: one chevron that turns to point up while it is [expanded],
 * instead of two icons that swap.
 *
 * @param contentDescription Null when the row around it already says what a tap does.
 */
@Composable
fun ExpandChevron(expanded: Boolean, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Icon(
        imageVector = Icons.Outlined.ExpandMore,
        contentDescription = contentDescription,
        modifier = modifier.chevronRotation(expanded),
    )
}
