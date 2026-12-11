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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.views

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size

/**
 * Full-width Quick Tools overview widget for the Water Eject tone tool.
 */
@Composable
internal fun WaterEjectWidget(
    tile: ToolkitTile,
    modifier: Modifier,
    onOpen: () -> Unit,
) {
    val colors = ToolCardDefaults.colors(accent = tile.accent)
    LiveWidget(
        label = stringResource(id = tile.titleResId),
        colors = colors,
        faceShape = tile.icon.backgroundShape(),
        value = "165 Hz",
        note = stringResource(id = R.string.widget_water_note),
        onClick = onOpen,
        modifier = modifier,
    ) {
        Icon(
            imageVector = ToolSymbols.WaterDrop,
            contentDescription = null,
            modifier = Modifier.size(size = MaterialTheme.size.extraExtraLarge),
            tint = colors.onContainer,
        )
    }
}
