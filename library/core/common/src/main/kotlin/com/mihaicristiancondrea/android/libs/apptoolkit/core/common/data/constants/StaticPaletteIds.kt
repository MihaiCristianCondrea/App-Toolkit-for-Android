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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants

import java.util.Collections

/**
 * Supported static palette identifiers.
 */
object StaticPaletteIds {
    const val MONOCHROME = "monochrome"
    const val GOOGLE_BLUE = "blue"
    const val PURPLE = "purple"
    const val ANDROID = "android"
    const val GREEN = "green"
    const val RED = "red"
    const val ORANGE = "orange"
    const val YELLOW = "yellow"

    const val ROSE = "rose"
    const val CHRISTMAS = "christmas"
    const val HALLOWEEN = "halloween"
    const val SKIN = "skin"

    const val DEFAULT = "default"

    /**
     * Supported static palette identifiers in display order, starting with [DEFAULT].
     *
     * Read-only at runtime as well as in its type, because palette normalization reads it: a cast
     * to a mutable list cannot change which stored ids are kept.
     */
    val withDefault: List<String> = Collections.unmodifiableList(listOf(
        DEFAULT,
        MONOCHROME,
        GOOGLE_BLUE,
        PURPLE,
        ANDROID,
        GREEN,
        RED,
        ORANGE,
        YELLOW,
        ROSE,
        CHRISTMAS,
        HALLOWEEN,
        SKIN,
    ))
}
