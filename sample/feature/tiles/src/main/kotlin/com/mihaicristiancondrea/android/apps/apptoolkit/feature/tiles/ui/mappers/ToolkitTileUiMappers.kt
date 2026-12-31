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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers

import androidx.annotation.StringRes
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.CategoryVisuals
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.TileVisuals
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal fun List<ToolkitTileCategoryData>.toToolkitTileCategories(): ImmutableList<ToolkitTileCategory> =
    map { category ->
        val categoryVisuals = category.id.categoryVisuals()
        ToolkitTileCategory(
            id = category.id,
            titleResId = categoryVisuals.titleResId,
            icon = categoryVisuals.icon,
            tiles = category.tiles.map(ToolkitTileData::toToolkitTile).toImmutableList(),
        )
    }.toImmutableList()

internal fun ToolkitTileData.toToolkitTile(): ToolkitTile {
    val visuals = id.tileVisuals()
    return ToolkitTile(
        id = id,
        titleResId = visuals.titleResId,
        summaryResId = visuals.summaryResId,
        icon = visuals.icon,
        status = status,
        kind = kind,
        quickTool = quickTool,
        requestKey = requestKey,
    )
}

private fun String.categoryVisuals(): CategoryVisuals = when (this) {
    "sensors" -> CategoryVisuals(R.string.section_sensors, ToolkitTileIcon.Compass)
    "utilities" -> CategoryVisuals(R.string.tiles_category_utilities, ToolkitTileIcon.Dice)
    "chance" -> CategoryVisuals(R.string.section_chance, ToolkitTileIcon.Dice)
    "toys" -> CategoryVisuals(R.string.section_toys, ToolkitTileIcon.Toys)
    "measure" -> CategoryVisuals(R.string.measure_title, ToolkitTileIcon.Ruler)
    "sound" -> CategoryVisuals(R.string.section_sound, ToolkitTileIcon.Water)
    "system" -> CategoryVisuals(R.string.section_light, ToolkitTileIcon.FlashDimmer)
    "wellbeing" -> CategoryVisuals(R.string.tiles_category_wellbeing, ToolkitTileIcon.Breathing)
    "colors" -> CategoryVisuals(R.string.tiles_category_colors, ToolkitTileIcon.Palette)
    else -> error("Unknown Toolkit Tiles category: $this")
}

private fun String.tileVisuals(): TileVisuals = when (this) {
    ToolkitTileIds.DECISION_WHEEL -> TileVisuals(R.string.wheel_title, R.string.wheel_summary, ToolkitTileIcon.Wheel)
    ToolkitTileIds.WATER_EJECT -> TileVisuals(R.string.water_title, R.string.water_summary, ToolkitTileIcon.Water)
    ToolkitTileIds.BELL -> TileVisuals(R.string.bell_title, R.string.bell_summary, ToolkitTileIcon.Bell)
    ToolkitTileIds.BUBBLE_LEVEL -> TileVisuals(
        R.string.tile_bubble_level_title,
        R.string.tile_bubble_level_summary,
        ToolkitTileIcon.Level
    )

    ToolkitTileIds.COMPASS -> TileVisuals(
        R.string.tile_compass_title,
        R.string.tile_compass_summary,
        ToolkitTileIcon.Compass
    )

    ToolkitTileIds.REACTION_TEST -> TileVisuals(
        R.string.tile_reaction_test_title,
        R.string.tile_reaction_test_summary,
        ToolkitTileIcon.Timer
    )

    ToolkitTileIds.COIN_FLIP -> TileVisuals(
        R.string.tile_coin_flip_title,
        R.string.tile_coin_flip_summary,
        ToolkitTileIcon.Coin
    )

    ToolkitTileIds.DICE_ROLL -> TileVisuals(
        R.string.tile_dice_roll_title,
        R.string.tile_dice_roll_summary,
        ToolkitTileIcon.Dice
    )

    ToolkitTileIds.COUNTER -> TileVisuals(
        R.string.tile_counter_title,
        R.string.tile_counter_summary,
        ToolkitTileIcon.Counter
    )

    ToolkitTileIds.DIGIT_COUNTER -> TileVisuals(
        R.string.tile_digit_counter_title,
        R.string.tile_digit_counter_summary,
        ToolkitTileIcon.DigitCounter
    )

    ToolkitTileIds.MATERIAL_COLORS -> TileVisuals(
        R.string.tool_material_colors_title,
        R.string.tool_material_colors_summary,
        ToolkitTileIcon.Palette
    )

    ToolkitTileIds.MORSE -> TileVisuals(
        R.string.tile_morse_title,
        R.string.tile_morse_summary,
        ToolkitTileIcon.Morse
    )

    ToolkitTileIds.FLASH_DIMMER -> TileVisuals(
        R.string.tile_flash_dimmer_title,
        R.string.tile_flash_dimmer_summary,
        ToolkitTileIcon.FlashDimmer
    )

    ToolkitTileIds.BREATHING -> TileVisuals(
        R.string.tile_breathing_title,
        R.string.tile_breathing_summary,
        ToolkitTileIcon.Breathing
    )

    ToolkitTileIds.SOS -> TileVisuals(
        R.string.morse_sos_title,
        R.string.morse_sos_summary,
        ToolkitTileIcon.Sos
    )

    ToolkitTileIds.UNIT_CONVERTER -> TileVisuals(R.string.tile_converter_title, R.string.tile_converter_summary, ToolkitTileIcon.Converter)
    ToolkitTileIds.RULER -> TileVisuals(R.string.tile_ruler_title, R.string.tile_ruler_summary, ToolkitTileIcon.Ruler)
    ToolkitTileIds.PROTRACTOR -> TileVisuals(R.string.tile_protractor_title, R.string.tile_protractor_summary, ToolkitTileIcon.Protractor)
    ToolkitTileIds.BILL_SPLITTER -> TileVisuals(R.string.tile_bill_splitter_title, R.string.tile_bill_splitter_summary, ToolkitTileIcon.BillSplitter)
    ToolkitTileIds.RANDOM_NUMBER -> TileVisuals(R.string.tile_random_number_title, R.string.tile_random_number_summary, ToolkitTileIcon.RandomNumber)
    else -> error("Unknown Toolkit Tile: $this")
}

@StringRes
internal fun ToolkitTileStatus.helperTitleResId(): Int = when (this) {
    ToolkitTileStatus.Added -> R.string.tool_status_added_title
    ToolkitTileStatus.Available -> R.string.tool_status_available_title
    ToolkitTileStatus.NotAdded -> R.string.tiles_how_to_add_title
    ToolkitTileStatus.Unsupported -> R.string.tool_status_unsupported_title
}

@StringRes
internal fun ToolkitTileStatus.helperSummaryResId(): Int = when (this) {
    ToolkitTileStatus.Added -> R.string.tool_status_added_summary
    ToolkitTileStatus.Available -> R.string.tool_status_available_summary
    ToolkitTileStatus.NotAdded -> R.string.tiles_how_to_add_summary
    ToolkitTileStatus.Unsupported -> R.string.tool_status_unsupported_summary
}
