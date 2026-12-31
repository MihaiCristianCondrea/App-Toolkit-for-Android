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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.DigitCount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.trackToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.contracts.CounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.views.CounterControls
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.toolCorners
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

@Composable
internal fun MeasureCountSectionWidgets(
    visibleTools: List<ToolkitTile>,
    counterState: CounterToolUiState,
    digits: DigitCount,
    reaction: ReactionTestToolUiState,
    onCounter: (CounterToolEvent) -> Unit,
    onOpenTool: (String) -> Unit,
    onStartReaction: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall)) {
        visibleTools.forEachIndexed { index, tile ->
            val shape = toolCorners(
                index = 0,
                size = 1,
                top = index == 0,
                bottom = index == visibleTools.lastIndex,
            )
            when (tile.id) {
                ToolkitTileIds.COUNTER -> {
                    val colors = ToolCardDefaults.colors(accent = tile.accent)
                    MeasureWidget(
                        tile = tile,
                        onOpen = { onOpenTool(tile.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id),
                        shape = shape,
                        colors = colors,
                        headerAction = {
                            TextButton(
                                onClick = { onCounter(CounterToolEvent.Reset) },
                                enabled = counterState.count > 0,
                            ) {
                                Icon(
                                    imageVector = ToolSymbols.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(size = ButtonDefaults.IconSize),
                                )
                                Spacer(modifier = Modifier.width(width = ButtonDefaults.IconSpacing))
                                Text(text = stringResource(id = R.string.tool_counter_reset))
                            }
                        },
                        padding = PaddingValues(
                            start = MaterialTheme.spacing.large,
                            end = MaterialTheme.spacing.large,
                            top = MaterialTheme.spacing.medium,
                            bottom = MaterialTheme.spacing.large,
                        ),
                        spacing = MaterialTheme.spacing.small,
                    ) {
                        CounterControls(
                            count = counterState.count,
                            colors = colors,
                            onIncrement = { onCounter(CounterToolEvent.Increment) },
                            onDecrement = { onCounter(CounterToolEvent.Decrement) },
                        )
                    }
                }

                ToolkitTileIds.DIGIT_COUNTER -> DigitCounterWidget(
                    tile = tile,
                    digits = digits,
                    shape = shape,
                    onOpen = { onOpenTool(tile.id) },
                    modifier = Modifier.trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id),
                )

                else -> ReactionWidget(
                    tile = tile,
                    bestMs = reaction.bestTimeMs,
                    shape = shape,
                    onOpen = { onOpenTool(tile.id) },
                    onStart = { onStartReaction(tile.id) },
                    modifier = Modifier.trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id),
                )
            }
        }
    }
}
