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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * Two connected buttons that share a row, or stack when either label would not fit in its half.
 * Translated labels are often much longer than the English ones, and larger text widens them again,
 * so the choice is made from the measured labels rather than from the screen size.
 *
 * It reads its width while composing, so it cannot sit inside a parent that asks for intrinsic sizes.
 *
 * @param startLabel The text [start] shows, measured in the style of a small labelled button.
 * @param endLabel The text [end] shows.
 * @param endFirstWhenStacked Puts [end] on top when they stack, for a pair whose filled button starts something and
 * whose other one only leaves.
 * @param start The first button. Apply the given modifier and shape to it.
 * @param end The second button. Apply the given modifier and shape to it.
 */
@Composable
fun ConnectedButtonPair(
    startLabel: String,
    endLabel: String,
    modifier: Modifier = Modifier,
    endFirstWhenStacked: Boolean = false,
    start: @Composable (Modifier, Shape) -> Unit,
    end: @Composable (Modifier, Shape) -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val labelRoom = with(density) { ((maxWidth - MaterialTheme.spacing.extraSmall) / 2 - 60.dp).toPx() }
        val fits = listOf(startLabel, endLabel).all { label ->
            measurer.measure(text = label, style = style, maxLines = 1, softWrap = false).size.width <= labelRoom
        }
        if (fits) {
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                start(Modifier.weight(1f), ButtonGroupDefaults.connectedLeadingButtonShape)
                end(Modifier.weight(1f), ButtonGroupDefaults.connectedTrailingButtonShape)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                val (top, bottom) = if (endFirstWhenStacked) end to start else start to end
                top(Modifier.fillMaxWidth(), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                bottom(Modifier.fillMaxWidth(), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp))
            }
        }
    }
}
