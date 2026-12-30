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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.StaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isChristmasSeason
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isHalloweenSeason
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.WallpaperSwatchColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.WallpaperColorOptionCard
import kotlinx.collections.immutable.ImmutableList

/**
 * The static palettes, with a badge on a holiday palette during its season. [selectedId] is null
 * while wallpaper colors are on.
 */
@Composable
internal fun StaticPaletteRow(
    options: ImmutableList<String>,
    swatches: ImmutableList<WallpaperSwatchColors>,
    selectedId: String?,
    isChristmasSeason: Boolean,
    isHalloweenSeason: Boolean,
    state: LazyListState,
    contentPadding: PaddingValues,
    onSelected: (id: String, seasonal: Boolean) -> Unit,
) {
    LazyRow(
        state = state,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(
            space = MaterialTheme.spacing.medium,
            alignment = Alignment.CenterHorizontally,
        ),
    ) {
        itemsIndexed(items = options, key = { _, id -> id }) { index, id ->
            val seasonal: Boolean = (isChristmasSeason && id == StaticPaletteIds.CHRISTMAS) ||
                (isHalloweenSeason && id == StaticPaletteIds.HALLOWEEN)
            WallpaperColorOptionCard(
                colors = swatches[index],
                selected = id == selectedId,
                showSeasonalBadge = seasonal,
                onClick = { onSelected(id, seasonal) },
            )
        }
    }
}
