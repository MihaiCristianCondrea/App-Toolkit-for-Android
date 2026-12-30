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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants

/** When an item of a list counts as seen. */
object ItemListExposureConstants {
    /** How long an item must stay at least half on screen to count as seen. */
    const val SETTLE_MILLIS: Long = 1_000L

    /** The share of an item that must be on screen for it to count as visible. */
    const val MIN_VISIBLE_FRACTION: Float = 0.5f
}
