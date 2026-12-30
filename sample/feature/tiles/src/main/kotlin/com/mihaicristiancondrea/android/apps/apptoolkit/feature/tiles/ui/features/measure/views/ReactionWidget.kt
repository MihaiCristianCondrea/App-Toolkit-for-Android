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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.styles.MeasureWidgetDetailStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.styles.MeasureWidgetTitleStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility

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
    val colors = ToolCardDefaults.colors(accent = tile.accent)
    Surface(
        onClick = onOpen,
        modifier = modifier
            .fillMaxWidth()
            .animateVisibility(),
        shape = shape,
        color = colors.container,
        contentColor = colors.onContainer,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.largeIncreased,
                vertical = MaterialTheme.spacing.large,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large),
        ) {
            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
            ) {
                Text(
                    text = stringResource(id = tile.titleResId),
                    style = MeasureWidgetTitleStyle,
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.small),
                ) {
                    Text(
                        text = bestMs?.let {
                            stringResource(id = R.string.tool_reaction_test_time_format, it.toInt())
                        } ?: stringResource(id = R.string.widget_reaction_ready),
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = stringResource(
                            id = if (bestMs != null) {
                                R.string.widget_reaction_best
                            } else {
                                R.string.widget_reaction_prompt
                            },
                        ),
                        style = MeasureWidgetDetailStyle,
                        color = colors.supporting,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
            }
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
}
