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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ColorTable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility

/**
 * Real scheme roles arranged as one connected bento, rather than nested cards.
 *
 * Wider fonts use fewer columns instead of clipping role names or ARGB values.
 */
@Composable
internal fun AppColorBento(table: ColorTable, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        Text(table.title, style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints {
            val fontScale = LocalDensity.current.fontScale
            val columns = when {
                fontScale > 1.6f -> 1
                maxWidth < 360.dp || fontScale > 1.2f -> 2
                else -> 3
            }
            val outer = MaterialTheme.shapes.extraLarge
            val inner = MaterialTheme.shapes.small
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                table.colors.firstOrNull()?.let { color ->
                    ColorSwatch(
                        name = color.name,
                        color = color.color,
                        hero = true,
                        shape = outer.copy(bottomStart = inner.bottomStart, bottomEnd = inner.bottomEnd),
                        modifier = Modifier.fillMaxWidth().animateVisibility(index = 0),
                    )
                }
                val rows = table.colors.drop(1).chunked(columns)
                rows.forEachIndexed { rowIndex, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                        row.forEachIndexed { columnIndex, color ->
                            val lastRow = rowIndex == rows.lastIndex
                            ColorSwatch(
                                name = color.name,
                                color = color.color,
                                shape = inner.copy(
                                    bottomEnd = if (lastRow && columnIndex == row.lastIndex) outer.bottomEnd else inner.bottomEnd,
                                    bottomStart = if (lastRow && columnIndex == 0) outer.bottomStart else inner.bottomStart,
                                ),
                                modifier = Modifier.weight(1f)
                                    .animateVisibility(index = 1 + rowIndex * columns + columnIndex),
                            )
                        }
                    }
                }
            }
        }
    }
}
