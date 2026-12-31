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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.DigitCount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.views.DigitBar
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.formatDigitTotal
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/** Full-width Measure card for Digit Counter: the last text's number of digits, and a small bar for each digit. */
@Composable
internal fun DigitCounterWidget(
    tile: ToolkitTile,
    digits: DigitCount,
    shape: Shape,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = formatDigitTotal(total = digits.total)
    MeasureRowWidget(
        tile = tile,
        value = total.number,
        detail = total.after.trim(),
        shape = shape,
        onOpen = onOpen,
        modifier = modifier,
    ) { colors ->
        Row(horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall)) {
            digits.shares.forEach { share ->
                DigitBar(
                    share = share,
                    visible = true,
                    color = if (share > 0f) colors.accent else colors.accent.copy(alpha = 0.3f),
                    modifier = Modifier
                        .width(width = 6.dp)
                        .height(height = 48.dp),
                )
            }
        }
    }
}
