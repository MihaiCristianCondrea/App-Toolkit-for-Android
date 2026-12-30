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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.suggestions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier

/**
 * One thing a page without results offers instead.
 *
 * @property label What it is called, such as a tool or an app.
 * @property detail A short figure at the end of the tile, such as a size or a count.
 * @property mark Its picture. The modifier it gets sets the size.
 */
@Immutable
class Suggestion(
    val label: String,
    val detail: String? = null,
    val mark: @Composable (Modifier) -> Unit,
    val onClick: () -> Unit,
)
