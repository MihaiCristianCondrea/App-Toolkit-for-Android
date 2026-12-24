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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.DiceCubeFace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.DiceFaceDefinition
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.Vec3

/** The die as a cube: its six faces and the number on each. */
internal object DiceCubeConstants {
    val FACE_NUMBERS = mapOf(
        DiceCubeFace.Top to 1,
        DiceCubeFace.Bottom to 6,
        DiceCubeFace.Front to 2,
        DiceCubeFace.Back to 5,
        DiceCubeFace.Right to 3,
        DiceCubeFace.Left to 4,
    )

    val FACES: List<DiceFaceDefinition> = listOf(
        DiceFaceDefinition(
            face = DiceCubeFace.Front,
            vertices = listOf(
                Vec3(x = -1f, y = -1f, z = 1f),
                Vec3(x = 1f, y = -1f, z = 1f),
                Vec3(x = 1f, y = 1f, z = 1f),
                Vec3(x = -1f, y = 1f, z = 1f),
            ),
            normal = Vec3(x = 0f, y = 0f, z = 1f),
        ),
        DiceFaceDefinition(
            face = DiceCubeFace.Back,
            vertices = listOf(
                Vec3(x = 1f, y = -1f, z = -1f),
                Vec3(x = -1f, y = -1f, z = -1f),
                Vec3(x = -1f, y = 1f, z = -1f),
                Vec3(x = 1f, y = 1f, z = -1f),
            ),
            normal = Vec3(x = 0f, y = 0f, z = -1f),
        ),
        DiceFaceDefinition(
            face = DiceCubeFace.Right,
            vertices = listOf(
                Vec3(x = 1f, y = -1f, z = 1f),
                Vec3(x = 1f, y = -1f, z = -1f),
                Vec3(x = 1f, y = 1f, z = -1f),
                Vec3(x = 1f, y = 1f, z = 1f),
            ),
            normal = Vec3(x = 1f, y = 0f, z = 0f),
        ),
        DiceFaceDefinition(
            face = DiceCubeFace.Left,
            vertices = listOf(
                Vec3(x = -1f, y = -1f, z = -1f),
                Vec3(x = -1f, y = -1f, z = 1f),
                Vec3(x = -1f, y = 1f, z = 1f),
                Vec3(x = -1f, y = 1f, z = -1f),
            ),
            normal = Vec3(x = -1f, y = 0f, z = 0f),
        ),
        DiceFaceDefinition(
            face = DiceCubeFace.Top,
            vertices = listOf(
                Vec3(x = -1f, y = -1f, z = -1f),
                Vec3(x = 1f, y = -1f, z = -1f),
                Vec3(x = 1f, y = -1f, z = 1f),
                Vec3(x = -1f, y = -1f, z = 1f),
            ),
            normal = Vec3(x = 0f, y = -1f, z = 0f),
        ),
        DiceFaceDefinition(
            face = DiceCubeFace.Bottom,
            vertices = listOf(
                Vec3(x = -1f, y = 1f, z = 1f),
                Vec3(x = 1f, y = 1f, z = 1f),
                Vec3(x = 1f, y = 1f, z = -1f),
                Vec3(x = -1f, y = 1f, z = -1f),
            ),
            normal = Vec3(x = 0f, y = 1f, z = 0f),
        ),
    )
}
