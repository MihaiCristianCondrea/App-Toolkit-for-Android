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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitQuickTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolSheetVisit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.BellToolSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.BillSplitterToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.BreathingToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.CoinFlipToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.CompassToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.CounterToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.DiceRollToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.DigitCounterToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.FlashDimmerToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.LevelToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.MorseToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.ProtractorToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.RandomNumberToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.ReactionTestToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.RulerToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.UnitConverterToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.watereject.WaterEjectToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.WheelToolSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolAccentTheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.previews.GenericToolPreview
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * Opens [tile] in its existing tool sheet or dedicated dialog.
 *
 * [onClose] returns to the workspace or search results. [onAddTile] and [onSetupTile] handle
 * Quick Settings actions. [startReaction] starts a round when opening Reaction Test.
 * [onAddPaintChipsWidget] offers widget pinning from Material Colors when available.
 *
 * The sheet reaches behind the system navigation; its last control stays above it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolkitToolBottomSheet(
    tile: ToolkitTile,
    onClose: () -> Unit,
    onAddTile: () -> Unit,
    onSetupTile: () -> Unit,
    startReaction: Boolean = false,
    onAddPaintChipsWidget: (() -> Boolean)? = null,
) {
    if (tile.quickTool == ToolkitQuickTool.MaterialColors) {
        MaterialColorsToolDialog(onClose = onClose, onAddWidget = onAddPaintChipsWidget)
        return
    }
    ToolSheetVisit(toolId = tile.id)
    when (tile.id) {
        ToolkitTileIds.PROTRACTOR -> {
            ProtractorToolSheet(tile = tile, onClose = onClose)
            return
        }
        ToolkitTileIds.RULER -> {
            RulerToolSheet(tile = tile, onClose = onClose)
            return
        }
    }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    ModalBottomSheet(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        sheetState = sheetState,
        onDismissRequest = onClose,
        dragHandle = null,
    ) {
        ToolAccentTheme(accent = tile.accent) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tool_sheet_${tile.id}")
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            ) {
                if (tile.id == ToolkitTileIds.BELL) {
                    BellToolSheet(tile = tile, onClose = onClose)
                } else {
                    ToolSheetHeader(tile = tile, onClose = onClose)
                    ToolInteractiveContent(tile = tile, startReaction = startReaction)
                }
                ToolIntegrationSection(
                    tile = tile,
                    onAddTile = onAddTile,
                    onSetupTile = onSetupTile,
                )
            }
        }
    }
}

/** SOS and Morse are one tool: its message starts as SOS. */
@Composable
private fun ToolInteractiveContent(
    tile: ToolkitTile,
    startReaction: Boolean,
) {
    when (tile.id) {
        ToolkitTileIds.WATER_EJECT -> WaterEjectToolSheet()
        ToolkitTileIds.DECISION_WHEEL -> WheelToolSheet()
        ToolkitTileIds.COIN_FLIP -> CoinFlipToolSheet()
        ToolkitTileIds.DICE_ROLL -> DiceRollToolSheet()
        ToolkitTileIds.COUNTER -> CounterToolSheet()
        ToolkitTileIds.DIGIT_COUNTER -> DigitCounterToolSheet()
        ToolkitTileIds.COMPASS -> CompassToolSheet()
        ToolkitTileIds.BUBBLE_LEVEL -> LevelToolSheet()
        ToolkitTileIds.REACTION_TEST -> ReactionTestToolSheet(autoStart = startReaction)
        ToolkitTileIds.SOS, ToolkitTileIds.MORSE -> MorseToolSheet()
        ToolkitTileIds.BREATHING -> BreathingToolSheet()
        ToolkitTileIds.FLASH_DIMMER -> FlashDimmerToolSheet()
        ToolkitTileIds.PROTRACTOR -> Unit
        ToolkitTileIds.BILL_SPLITTER -> BillSplitterToolSheet()
        ToolkitTileIds.RANDOM_NUMBER -> RandomNumberToolSheet()
        ToolkitTileIds.UNIT_CONVERTER -> UnitConverterToolSheet()
        else -> GenericToolPreview(tile = tile)
    }
}
