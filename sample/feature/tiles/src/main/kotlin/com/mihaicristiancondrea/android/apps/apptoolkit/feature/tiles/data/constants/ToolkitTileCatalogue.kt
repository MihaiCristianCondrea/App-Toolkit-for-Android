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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitQuickTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * The Quick Tools catalogue, in display order. Every tile starts [ToolkitTileStatus.Available]; the
 * repository marks the ones that can be, or already are, in Quick Settings.
 */
internal object ToolkitTileCatalogue {
    /** The last Quick Tools section: Material Colors opens its full-height palette page. */
    val CATEGORIES: ImmutableList<ToolkitTileCategoryData> = persistentListOf(
        ToolkitTileCategoryData(id = "sensors", tiles = persistentListOf(
            tile(ToolkitTileIds.COMPASS), tile(ToolkitTileIds.BUBBLE_LEVEL),
        )),
        ToolkitTileCategoryData(id = "system", tiles = persistentListOf(
            tile(ToolkitTileIds.FLASH_DIMMER, requestKey = ToolkitTileIds.FLASH_DIMMER), tile(ToolkitTileIds.SOS),
        )),
        ToolkitTileCategoryData(id = "sound", tiles = persistentListOf(tile(ToolkitTileIds.WATER_EJECT))),
        ToolkitTileCategoryData(id = "wellbeing", tiles = persistentListOf(tile(ToolkitTileIds.BREATHING))),
        ToolkitTileCategoryData(id = "colors", tiles = persistentListOf(
            tile(ToolkitTileIds.MATERIAL_COLORS, quickTool = ToolkitQuickTool.MaterialColors),
        )),
        ToolkitTileCategoryData(id = "chance", tiles = persistentListOf(
            tile(ToolkitTileIds.DECISION_WHEEL), tile(ToolkitTileIds.RANDOM_NUMBER),
            tile(ToolkitTileIds.COIN_FLIP, requestKey = ToolkitTileIds.COIN_FLIP),
            tile(ToolkitTileIds.DICE_ROLL, requestKey = ToolkitTileIds.DICE_ROLL),
        )),
        ToolkitTileCategoryData(id = "toys", tiles = persistentListOf(tile(ToolkitTileIds.BELL))),
        ToolkitTileCategoryData(id = "measure", tiles = persistentListOf(
            tile(ToolkitTileIds.RULER), tile(ToolkitTileIds.PROTRACTOR), tile(ToolkitTileIds.UNIT_CONVERTER),
            tile(ToolkitTileIds.BILL_SPLITTER), tile(ToolkitTileIds.COUNTER, requestKey = ToolkitTileIds.COUNTER),
            tile(ToolkitTileIds.DIGIT_COUNTER), tile(ToolkitTileIds.REACTION_TEST),
        )),
    )

    /** Each tool's section, such as `sensors` or `chance`, by tool. */
    val CATEGORY_IDS: Map<String, String> = CATEGORIES
        .flatMap { category -> category.tiles.map { tile -> tile.id to category.id } }
        .toMap()
}

private fun tile(
    id: String,
    status: ToolkitTileStatus = ToolkitTileStatus.Available,
    quickTool: ToolkitQuickTool? = null,
    requestKey: String? = null,
) = ToolkitTileData(id = id, status = status, quickTool = quickTool, requestKey = requestKey)
