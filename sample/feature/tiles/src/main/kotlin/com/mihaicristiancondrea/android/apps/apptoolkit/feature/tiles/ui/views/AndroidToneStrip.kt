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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.AndroidColorData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.AndroidColorTable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility

/**
 * One system palette's tones in a row that scrolls from edge to edge.
 *
 * @param selected The tone to scroll to and mark, when there is one.
 * @param margin The space beside the title, and before the first and after the last tone.
 */
@Composable
internal fun AndroidToneStrip(table: AndroidColorTable, selected: SystemShade?, margin: Dp) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        Text(
            text = table.title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = margin),
        )
        val tileWidth = 116.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val outer = MaterialTheme.shapes.extraLarge
        val inner = MaterialTheme.shapes.small
        val selectedIndex = table.colors.indexOfFirst { color -> color.shade == selected }
        val rowState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 1).coerceAtLeast(0))
        LaunchedEffect(selected, selectedIndex) {
            if (selected != null && selectedIndex >= 0) {
                rowState.scrollToItem(index = (selectedIndex - 1).coerceAtLeast(0))
            }
        }
        LazyRow(
            state = rowState,
            contentPadding = PaddingValues(horizontal = margin),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        ) {
            items(table.colors, key = AndroidColorData::name, contentType = { "swatch" }) { color ->
                ColorSwatch(
                    name = color.name,
                    color = colorResource(color.colorResId),
                    selected = color.shade == selected,
                    shape = inner.copy(
                        topStart = if (color == table.colors.first()) outer.topStart else inner.topStart,
                        bottomStart = if (color == table.colors.first()) outer.bottomStart else inner.bottomStart,
                        topEnd = if (color == table.colors.last()) outer.topEnd else inner.topEnd,
                        bottomEnd = if (color == table.colors.last()) outer.bottomEnd else inner.bottomEnd,
                    ),
                    modifier = Modifier.width(tileWidth).animateVisibility(),
                )
            }
        }
    }
}
