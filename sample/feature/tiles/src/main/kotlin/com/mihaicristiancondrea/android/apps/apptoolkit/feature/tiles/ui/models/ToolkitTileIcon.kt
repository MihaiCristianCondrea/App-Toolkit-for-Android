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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models

/**
 * A tool's glyph and the shapes behind it. It carries no colour: a tool's colours come from its
 * [ToolAccent], so tools that share an icon can still differ in colour.
 */
enum class ToolkitTileIcon {
    Wheel, Water, Bell, Toys, Protractor, BillSplitter, RandomNumber, Level, Compass, Coin, Dice, Counter, DigitCounter, Breathing, Sos, Morse, FlashDimmer, Palette, Timer, Converter, Ruler,
}
