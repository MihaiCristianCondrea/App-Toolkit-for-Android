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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.TopListFilters

/**
 * One chip in a [TopListFilters] row.
 *
 * @property value The filter this chip selects. Rows compare it against the current selection, so
 *   any type with a meaningful `equals` works, an enum entry being the usual one.
 * @property label Resolved chip text. Rows key their items on it, so keep it unique within a row.
 * @property icon Icon shown while the chip is not selected. Selected chips show a checkmark.
 */
@Immutable
data class FilterChipItem<T>(
    val value: T,
    val label: String,
    val icon: IconSource? = null,
)
