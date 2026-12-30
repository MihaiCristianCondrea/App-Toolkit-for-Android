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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.constants

/** The Bubble Level's drawing, in units of its own: [SIDE] of them span its width and its height. */
internal object LevelDrawingConstants {
    const val SIDE: Float = 364f

    /** How thick a tube is. */
    const val TUBE: Float = 72f

    /** The vial fills what the tubes leave free, up to a gap of 8. */
    const val VIAL_RADIUS: Float = (SIDE - TUBE - 8f) / 2f

    /** The radius of the vial's bubble. */
    const val BUBBLE: Float = 24f

    const val TUBE_BUBBLE_LENGTH: Float = 56f
    const val TUBE_BUBBLE_THICKNESS: Float = 44f

    /** How many times larger the bubble gets while it turns into the liquid below a horizon. */
    const val LIQUID_GROWTH: Float = 1000f
}
