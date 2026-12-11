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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.models

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Configuration describing one section of the Measure workspace.
 *
 * @property titleResId String resource for the section header.
 * @property icon Vector icon drawn beside the section header.
 * @property toolIds Ordered tool identifiers belonging to this section.
 * @property isStackedCountSection When true, renders full-width stacked cards for Counter and
 * Reaction Test rather than a two-column pair.
 * @property showsOverviewAdAfter When true, renders the Measure native ad placement immediately
 * after this section while no search query is active.
 */
@Immutable
internal data class MeasureSectionDefinition(
    @param:StringRes val titleResId: Int,
    val icon: ImageVector,
    val toolIds: List<String>,
    val isStackedCountSection: Boolean = false,
    val showsOverviewAdAfter: Boolean = false,
)
