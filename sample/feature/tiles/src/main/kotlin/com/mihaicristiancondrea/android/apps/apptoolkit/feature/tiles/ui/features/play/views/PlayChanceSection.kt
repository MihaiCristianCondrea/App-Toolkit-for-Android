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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.views

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.trackToolExposure

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.models.CoinSide
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.states.CoinFlipToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.views.CoinFlipTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.states.DiceRollToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.views.DiceRollTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.styles.chancePairCellShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.styles.chanceRowShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.states.RandomNumberToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.views.DecisionWheelVisual
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.AnimatedWidgetValue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetLabel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetNote
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetValue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * Renders the Play Chance card group matching `marketing/ui/src/screens/play.js`: connected tonal
 * cards for Decision Wheel, Random Number, Coin Flip, and Dice Roll, each in its tool's card colours.
 */
@Composable
internal fun PlayChanceSection(
    tools: List<ToolkitTile>,
    coin: CoinFlipToolUiState,
    dice: DiceRollToolUiState,
    random: RandomNumberToolUiState,
    wheel: WheelToolUiState,
    onFlip: () -> Unit,
    onRoll: () -> Unit,
    onOpenTool: (String) -> Unit,
) {
    val exposure: ToolExposure? = LocalToolExposure.current
    val wheelTile = tools.firstOrNull { it.id == ToolkitTileIds.DECISION_WHEEL }
    val randomTile = tools.firstOrNull { it.id == ToolkitTileIds.RANDOM_NUMBER }
    val pair = tools.filter {
        it.id == ToolkitTileIds.COIN_FLIP || it.id == ToolkitTileIds.DICE_ROLL
    }
    val rowCount = listOfNotNull(wheelTile, randomTile).size + if (pair.isEmpty()) 0 else 1
    val outer = MaterialTheme.shapes.extraLarge
    val inner = MaterialTheme.shapes.small

    ToolSection(
        title = stringResource(id = R.string.section_chance),
        icon = ToolSymbols.Rounded.Casino,
        modifier = Modifier,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall)) {
            var nextRowIndex = 0

            wheelTile?.let { tile ->
                val shape = chanceRowShape(
                    index = nextRowIndex++,
                    count = rowCount,
                    outer = outer,
                    inner = inner,
                )
                val colors = ToolCardDefaults.colors(accent = tile.accent)
                ChanceCard(
                    onClick = { onOpenTool(tile.id) },
                    shape = shape,
                    colors = colors,
                    modifier = Modifier.trackToolExposure(exposure = exposure, toolId = tile.id),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large),
                    ) {
                        Column(
                            modifier = Modifier.weight(weight = 1f),
                            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
                        ) {
                            WidgetLabel(
                                text = stringResource(id = tile.titleResId),
                                color = colors.supporting,
                                letterSpacing = 0.8f,
                            )
                            Text(
                                text = wheel.winner ?: stringResource(id = R.string.wheel_ready),
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
                                fontWeight = FontWeight.Medium,
                            )
                            val choiceCount = wheel.choices.size.takeIf { it >= 2 } ?: 2
                            Text(
                                text = pluralStringResource(
                                    id = R.plurals.widget_wheel_choices,
                                    count = choiceCount,
                                    choiceCount,
                                ),
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            )
                        }
                        DecisionWheelVisual(state = wheel, compact = true)
                    }
                }
            }

            randomTile?.let { tile ->
                val shape = chanceRowShape(
                    index = nextRowIndex++,
                    count = rowCount,
                    outer = outer,
                    inner = inner,
                )
                val colors = ToolCardDefaults.colors(accent = tile.accent)
                ChanceCard(
                    onClick = { onOpenTool(tile.id) },
                    shape = shape,
                    colors = colors,
                    modifier = Modifier.trackToolExposure(exposure = exposure, toolId = tile.id),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large),
                    ) {
                        Column(
                            modifier = Modifier.weight(weight = 1f),
                            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
                        ) {
                            WidgetLabel(text = stringResource(id = tile.titleResId), color = colors.supporting)
                            AnimatedWidgetValue(
                                value = random.result?.toString() ?: "?",
                                size = 48,
                            )
                            WidgetNote(
                                text = stringResource(
                                    id = R.string.tool_random_range,
                                    random.minimum.toLongOrNull() ?: 1L,
                                    random.maximum.toLongOrNull() ?: 100L,
                                ),
                                color = colors.accent,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(size = 88.dp)
                                .clip(shape = tile.icon.backgroundShape())
                                .background(color = colors.visualContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = ToolSymbols.Numbers,
                                contentDescription = null,
                                modifier = Modifier.size(size = 40.dp),
                                tint = colors.accent,
                            )
                        }
                    }
                }
            }

            if (pair.isNotEmpty()) {
                val rowShape = chanceRowShape(
                    index = nextRowIndex,
                    count = rowCount,
                    outer = outer,
                    inner = inner,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(intrinsicSize = IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
                ) {
                    pair.forEachIndexed { index, tile ->
                        val cellShape = chancePairCellShape(
                            index = index,
                            lastIndex = pair.lastIndex,
                            rowShape = rowShape,
                            inner = inner,
                        )
                        val colors = ToolCardDefaults.colors(accent = tile.accent)
                        ChanceCard(
                            onClick = { onOpenTool(tile.id) },
                            shape = cellShape,
                            colors = colors,
                            modifier = Modifier
                                .weight(weight = 1f)
                                .fillMaxHeight()
                                .trackToolExposure(exposure = exposure, toolId = tile.id),
                            centered = true,
                        ) {
                            WidgetLabel(
                                text = stringResource(id = tile.titleResId),
                                modifier = Modifier.align(alignment = Alignment.Start),
                                color = colors.supporting,
                            )
                            if (tile.id == ToolkitTileIds.COIN_FLIP) {
                                Box(
                                    modifier = Modifier.size(size = 128.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CoinFlipTool(
                                        side = coin.side,
                                        flipRequest = coin.request,
                                        onFlip = onFlip,
                                        compact = true,
                                    )
                                }
                                WidgetValue(
                                    text = stringResource(
                                        id = if (coin.side == CoinSide.Heads) {
                                            R.string.tile_service_heads
                                        } else {
                                            R.string.tile_service_tails
                                        },
                                    ),
                                    size = 24,
                                )
                                WidgetNote(
                                    text = stringResource(id = R.string.widget_coin_note),
                                    color = colors.accent,
                                )
                            } else {
                                Box(
                                    modifier = Modifier.size(size = 128.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    DiceRollTool(
                                        result = dice.result,
                                        rollRequest = dice.request,
                                        onRoll = onRoll,
                                        compact = true,
                                    )
                                }
                                WidgetValue(
                                    text = stringResource(id = R.string.widget_dice_value),
                                    size = 24,
                                )
                                WidgetNote(
                                    text = stringResource(id = R.string.widget_dice_note),
                                    color = colors.accent,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
