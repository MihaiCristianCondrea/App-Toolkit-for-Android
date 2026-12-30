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

import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton

/**
 * Full-width Measure overview card for Reaction Test, showing either the best recorded time or a
 * ready prompt alongside a Start button that opens the tool with a round running. The card takes the
 * tool's tonal colours; the green and red round states stay inside the tool itself.
 */
@Composable
internal fun ReactionWidget(
    tile: ToolkitTile,
    bestMs: Long?,
    shape: Shape,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeasureRowWidget(
        tile = tile,
        value = bestMs?.let {
            stringResource(id = R.string.tool_reaction_test_time_format, it.toInt())
        } ?: stringResource(id = R.string.widget_reaction_ready),
        detail = stringResource(
            id = if (bestMs != null) R.string.widget_reaction_best else R.string.widget_reaction_prompt,
        ),
        shape = shape,
        onOpen = onOpen,
        modifier = modifier,
    ) { colors ->
        GeneralButton(
            onClick = onStart,
            style = GeneralButtonStyle.Tonal,
            containerColor = colors.visualContainer,
            contentColor = colors.onContainer,
            icon = IconSource.Vector(imageVector = ToolSymbols.PlayArrow),
            iconSize = ButtonDefaults.IconSize,
            label = stringResource(id = R.string.tool_reaction_test_start),
        )
    }
}
