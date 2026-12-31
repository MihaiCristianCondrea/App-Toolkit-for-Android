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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.badgeShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.imageVector
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults

/**
 * Tool badge: [icon] in the [accent]'s colour on the accent's visual container, clipped to the
 * tool's badge shape, as the marketing kit's `shapeBadge` draws it.
 *
 * @param icon Tool icon descriptor supplying the vector glyph and badge shape.
 * @param accent The tool's colour identity.
 * @param size The badge's size. Tool sheets and dialogs head with 64 dp.
 * @param iconSize The glyph's size inside it.
 */
@Composable
internal fun TileIconBadge(
    icon: ToolkitTileIcon,
    accent: ToolAccent,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
) {
    val colors = ToolCardDefaults.colors(accent = accent)
    Box(
        modifier = modifier
            .size(size = size)
            .clip(shape = icon.badgeShape())
            .background(color = colors.visualContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon.imageVector(),
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(size = iconSize),
        )
    }
}
