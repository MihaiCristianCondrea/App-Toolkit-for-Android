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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.mappers

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.DiceCubeFace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.ProceduralDiceColors

/** The centres of the kit's 3 x 3 pip grid: 16 px of padding and 5 px gaps on an 86 px face. */
internal fun pipCentersFor(value: Int): List<Offset> {
    val topLeft = Offset(x = 0.271f, y = 0.271f)
    val topRight = Offset(x = 0.729f, y = 0.271f)
    val center = Offset(x = 0.5f, y = 0.5f)
    val middleLeft = Offset(x = 0.271f, y = 0.5f)
    val middleRight = Offset(x = 0.729f, y = 0.5f)
    val bottomLeft = Offset(x = 0.271f, y = 0.729f)
    val bottomRight = Offset(x = 0.729f, y = 0.729f)

    return when (value) {
        1 -> listOf(center)

        2 -> listOf(
            topLeft,
            bottomRight,
        )

        3 -> listOf(
            topLeft,
            center,
            bottomRight,
        )

        4 -> listOf(
            topLeft,
            topRight,
            bottomLeft,
            bottomRight,
        )

        5 -> listOf(
            topLeft,
            topRight,
            center,
            bottomLeft,
            bottomRight,
        )

        else -> listOf(
            topLeft,
            topRight,
            middleLeft,
            middleRight,
            bottomLeft,
            bottomRight,
        )
    }
}

internal fun targetAnglesFor(value: Int): Pair<Float, Float> {
    return when (value) {
        1 -> -90f to 0f
        2 -> 0f to 0f
        3 -> 0f to -90f
        4 -> 0f to 90f
        5 -> 0f to 180f
        6 -> 90f to 0f
        else -> 0f to 0f
    }
}

internal fun ProceduralDiceColors.colorFor(face: DiceCubeFace): Color {
    return when (face) {
        DiceCubeFace.Front,
        DiceCubeFace.Back -> frontFaceColor

        DiceCubeFace.Left,
        DiceCubeFace.Right -> sideFaceColor

        DiceCubeFace.Top,
        DiceCubeFace.Bottom -> topFaceColor
    }
}
