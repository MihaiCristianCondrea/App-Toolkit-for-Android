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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.Cookie16Shape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.Cookie8Shape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.KitShape

internal fun ToolkitTileIcon.imageVector(): ImageVector = when (this) {
    ToolkitTileIcon.Wheel -> ToolSymbols.RotateRight
    ToolkitTileIcon.Water -> ToolSymbols.WaterDrop
    ToolkitTileIcon.Bell -> ToolSymbols.Notifications
    ToolkitTileIcon.Toys -> ToolSymbols.Rounded.Toys
    ToolkitTileIcon.Protractor -> ToolSymbols.Architecture
    ToolkitTileIcon.BillSplitter -> ToolSymbols.Calculate
    ToolkitTileIcon.RandomNumber -> ToolSymbols.Casino
    ToolkitTileIcon.Level -> ToolSymbols.Straighten
    ToolkitTileIcon.Compass -> ToolSymbols.Explore
    ToolkitTileIcon.Coin -> ToolSymbols.MonetizationOn
    ToolkitTileIcon.Dice -> ToolSymbols.Casino
    ToolkitTileIcon.Counter -> ToolSymbols.Dehaze
    ToolkitTileIcon.DigitCounter -> ToolSymbols.Pin
    ToolkitTileIcon.Breathing -> ToolSymbols.Favorite
    ToolkitTileIcon.Sos -> ToolSymbols.Emergency
    ToolkitTileIcon.Morse -> ToolSymbols.Emergency
    ToolkitTileIcon.FlashDimmer -> ToolSymbols.FlashlightOn
    ToolkitTileIcon.Palette -> ToolSymbols.Palette
    ToolkitTileIcon.Timer -> ToolSymbols.Timer
    ToolkitTileIcon.Converter -> ToolSymbols.Straighten
    ToolkitTileIcon.Ruler -> ToolSymbols.SquareFoot
}

/** The kit's shape behind a tool's live face (see [KitShape]). */
@Composable
internal fun ToolkitTileIcon.backgroundShape(): Shape = when (this) {
    ToolkitTileIcon.Compass -> Cookie8Shape
    ToolkitTileIcon.Level -> Cookie16Shape
    ToolkitTileIcon.Sos, ToolkitTileIcon.Morse -> KitShape.Cookie7
    ToolkitTileIcon.FlashDimmer -> KitShape.Burst
    ToolkitTileIcon.Water, ToolkitTileIcon.Bell, ToolkitTileIcon.Protractor,
    ToolkitTileIcon.Converter, ToolkitTileIcon.Timer, ToolkitTileIcon.Toys -> KitShape.Cookie9
    ToolkitTileIcon.Breathing, ToolkitTileIcon.BillSplitter, ToolkitTileIcon.Palette -> KitShape.SoftBurst
    ToolkitTileIcon.Counter -> KitShape.Flower
    ToolkitTileIcon.Coin, ToolkitTileIcon.Dice, ToolkitTileIcon.Ruler, ToolkitTileIcon.Wheel -> KitShape.Cookie12
    ToolkitTileIcon.RandomNumber, ToolkitTileIcon.DigitCounter -> KitShape.Gem
}

/**
 * The shape of a tool's badge in its sheet header, the kit's `TOOLS[id].shape`. It is the live face's
 * shape for every tool but two: the compass and the level draw their faces in the brand cookies and
 * their badges in the kit's `sunny` and `pill`.
 */
@Composable
internal fun ToolkitTileIcon.badgeShape(): Shape = when (this) {
    ToolkitTileIcon.Compass -> KitShape.Sunny
    ToolkitTileIcon.Level -> KitShape.Pill
    else -> backgroundShape()
}
