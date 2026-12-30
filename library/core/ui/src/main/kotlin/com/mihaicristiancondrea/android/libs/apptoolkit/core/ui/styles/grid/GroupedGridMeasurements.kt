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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.DimensionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.grid.GroupedGrid

/**
 * The five size classes a [GroupedGrid] cell can be drawn at.
 *
 * A caller picks a size the way it picks one for a button, and everything else a cell needs at that
 * size follows from the entry rather than being restated at the call site: icon badge, glyph,
 * content padding, the gap after the badge, and title/subtitle typography.
 *
 * [Medium] is the default because it is the size the storage and media breakdowns were drawn at
 * before this component existed: a 48dp badge inside 16dp of padding.
 */
enum class GroupedGridMeasurements {
    ExtraSmall,
    Small,
    Medium,
    Large,
    ExtraLarge,
}

/**
 * Minimum height of a cell at this size class.
 *
 * It is a minimum rather than a fixed height: a title that wraps grows its own cell, and the row it
 * sits in matches the tallest cell in it. Callers aligning a sibling composable with a grid should
 * measure against this value.
 */
val GroupedGridMeasurements.cellHeight: Dp
    get() = when (this) {
        GroupedGridMeasurements.ExtraSmall -> 56.dp
        GroupedGridMeasurements.Small -> 64.dp
        GroupedGridMeasurements.Medium -> 80.dp
        GroupedGridMeasurements.Large -> 96.dp
        GroupedGridMeasurements.ExtraLarge -> 112.dp
    }

/** Size of the badge behind the icon of a cell. */
val GroupedGridMeasurements.iconContainerSize: Dp
    get() = when (this) {
        GroupedGridMeasurements.ExtraSmall -> 32.dp
        GroupedGridMeasurements.Small -> 40.dp
        GroupedGridMeasurements.Medium -> 48.dp
        GroupedGridMeasurements.Large -> 56.dp
        GroupedGridMeasurements.ExtraLarge -> 64.dp
    }

internal val GroupedGridMeasurements.iconSize: Dp
    get() = when (this) {
        GroupedGridMeasurements.ExtraSmall -> 18.dp
        GroupedGridMeasurements.Small -> 20.dp
        GroupedGridMeasurements.Medium -> 24.dp
        GroupedGridMeasurements.Large -> 28.dp
        GroupedGridMeasurements.ExtraLarge -> 32.dp
    }

internal val GroupedGridMeasurements.contentPadding: PaddingValues
    get() = when (this) {
        GroupedGridMeasurements.ExtraSmall -> PaddingValues(
            horizontal = DimensionConstants.Level12,
            vertical = DimensionConstants.Level8,
        )

        GroupedGridMeasurements.Small -> PaddingValues(all = DimensionConstants.Level12)
        GroupedGridMeasurements.Medium -> PaddingValues(all = DimensionConstants.Level16)
        GroupedGridMeasurements.Large -> PaddingValues(all = DimensionConstants.Level16)
        GroupedGridMeasurements.ExtraLarge -> PaddingValues(all = DimensionConstants.Level24)
    }

internal val GroupedGridMeasurements.iconSpacing: Dp
    get() = when (this) {
        GroupedGridMeasurements.ExtraSmall -> DimensionConstants.Level8
        GroupedGridMeasurements.Small -> DimensionConstants.Level12
        GroupedGridMeasurements.Medium -> DimensionConstants.Level12
        GroupedGridMeasurements.Large -> DimensionConstants.Level16
        GroupedGridMeasurements.ExtraLarge -> DimensionConstants.Level16
    }

@Composable
internal fun GroupedGridMeasurements.titleTextStyle(): TextStyle = when (this) {
    GroupedGridMeasurements.ExtraSmall -> MaterialTheme.typography.labelLarge
    GroupedGridMeasurements.Small -> MaterialTheme.typography.titleSmall
    GroupedGridMeasurements.Medium -> MaterialTheme.typography.titleMedium
    GroupedGridMeasurements.Large -> MaterialTheme.typography.titleLarge
    GroupedGridMeasurements.ExtraLarge -> MaterialTheme.typography.headlineSmall
}

@Composable
internal fun GroupedGridMeasurements.subtitleTextStyle(): TextStyle = when (this) {
    GroupedGridMeasurements.ExtraSmall -> MaterialTheme.typography.labelSmall
    GroupedGridMeasurements.Small -> MaterialTheme.typography.bodySmall
    GroupedGridMeasurements.Medium -> MaterialTheme.typography.bodySmall
    GroupedGridMeasurements.Large -> MaterialTheme.typography.bodyMedium
    GroupedGridMeasurements.ExtraLarge -> MaterialTheme.typography.bodyMedium
}
