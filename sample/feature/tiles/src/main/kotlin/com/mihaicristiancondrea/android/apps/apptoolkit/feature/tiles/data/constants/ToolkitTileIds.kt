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

object ToolkitTileIds {
    const val DECISION_WHEEL: String = "decision_wheel"
    const val WATER_EJECT: String = "water_eject"
    const val COIN_FLIP = "coin_flip"
    const val DICE_ROLL = "dice_roll"
    const val BELL = "bell"
    const val COUNTER = "counter"
    const val DIGIT_COUNTER = "digit_counter"
    const val COMPASS = "compass"
    const val BUBBLE_LEVEL = "bubble_level"
    const val REACTION_TEST = "reaction_test"
    const val SOS = "sos"
    const val MORSE = "morse"
    const val BREATHING = "breathing"
    const val FLASH_DIMMER = "flash_dimmer"
    const val UNIT_CONVERTER = "unit_converter"
    const val RULER = "ruler"
    const val PROTRACTOR = "protractor"
    const val BILL_SPLITTER = "bill_splitter"
    const val RANDOM_NUMBER = "random_number"
    const val MATERIAL_COLORS = "material_colors"

    /** The tools that need the camera torch, hidden on a device without one. */
    val TORCH_TOOLS: Set<String> = setOf(FLASH_DIMMER, MORSE, SOS)
}
