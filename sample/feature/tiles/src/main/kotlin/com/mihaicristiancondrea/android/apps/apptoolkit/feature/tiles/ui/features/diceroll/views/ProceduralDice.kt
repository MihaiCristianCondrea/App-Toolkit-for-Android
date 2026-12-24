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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.views

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceCubeConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.CORNER_RADIUS_FRACTION
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.CUBE_HALF_SIZE_FRACTION
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.FULL_CIRCLE_RADIANS
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.PIP_RADIUS
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.PIP_SEGMENT_COUNT
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.mappers.colorFor
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.mappers.pipCentersFor
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.DiceFaceDefinition
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.ProceduralDiceColors
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.RenderedDiceFace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.Vec3
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.transformers.bilinear
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.transformers.project
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.transformers.rotate
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.transformers.toRadians
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws the die at the given rotations.
 *
 * The rotations are read only while drawing, so a roll redraws the die on each frame without
 * recomposing it or the button below it.
 *
 * Depends only on the size, so it is built when the size changes, not on every frame.
 */
@Composable
internal fun MaterialProceduralDice3D(
    value: Int,
    rotationX: () -> Float,
    rotationY: () -> Float,
    rotationZ: () -> Float,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    val colors = ProceduralDiceColors(
        frontFaceColor = colorScheme.tertiaryContainer,
        sideFaceColor = colorScheme.secondaryContainer,
        topFaceColor = colorScheme.primaryContainer,
        edgeColor = colorScheme.outline,
        pipColor = colorScheme.onPrimaryContainer,
    )

    val fillPaint = remember {
        Paint().apply {
            style = PaintingStyle.Fill
            isAntiAlias = true
        }
    }

    val strokePaint = remember {
        Paint().apply {
            style = PaintingStyle.Stroke
            strokeJoin = StrokeJoin.Round
            strokeCap = StrokeCap.Round
            isAntiAlias = true
        }
    }

    val path = remember { Path() }
    val pipPath = remember { Path() }

    Spacer(
        modifier = modifier.drawWithCache {
            val cornerEffect = PathEffect.cornerPathEffect(
                min(size.width, size.height) * CUBE_HALF_SIZE_FRACTION * CORNER_RADIUS_FRACTION,
            )
            onDrawBehind {
                drawProceduralDiceCube(
                    rotationX = rotationX(),
                    rotationY = rotationY(),
                    rotationZ = rotationZ(),
                    colors = colors,
                    fillPaint = fillPaint,
                    strokePaint = strokePaint,
                    cornerEffect = cornerEffect,
                    reusablePath = path,
                    reusablePipPath = pipPath,
                )
            }
        },
    )
}

/** Faces that point away or are extremely thin are left out. */
internal fun DrawScope.drawProceduralDiceCube(
    rotationX: Float,
    rotationY: Float,
    rotationZ: Float,
    colors: ProceduralDiceColors,
    fillPaint: Paint,
    strokePaint: Paint,
    cornerEffect: PathEffect,
    reusablePath: Path,
    reusablePipPath: Path,
) {
    val center = Offset(
        x = size.width / 2f,
        y = size.height / 2f,
    )

    val cubeHalfSize: Float = min(
        a = size.width,
        b = size.height,
    ) * CUBE_HALF_SIZE_FRACTION

    val rotationXRadians: Double = rotationX.toRadians()
    val rotationYRadians: Double = rotationY.toRadians()
    val rotationZRadians: Double = rotationZ.toRadians()

    val renderedFaces: List<RenderedDiceFace> = DiceCubeConstants.FACES
        .map { faceDefinition: DiceFaceDefinition ->
            val rotatedVertices: List<Vec3> = faceDefinition.vertices.map { vertex: Vec3 ->
                vertex.rotate(
                    rotationX = rotationXRadians,
                    rotationY = rotationYRadians,
                    rotationZ = rotationZRadians,
                )
            }

            val rotatedNormal: Vec3 = faceDefinition.normal.rotate(
                rotationX = rotationXRadians,
                rotationY = rotationYRadians,
                rotationZ = rotationZRadians,
            )

            RenderedDiceFace(
                face = faceDefinition.face,
                corners = rotatedVertices.map { vertex: Vec3 ->
                    vertex.project(
                        center = center,
                        cubeHalfSize = cubeHalfSize,
                    )
                },
                facingCamera = rotatedNormal.z,
                depth = rotatedVertices.sumOf { vertex: Vec3 ->
                    vertex.z.toDouble()
                }.toFloat() / rotatedVertices.size,
                number = DiceCubeConstants.FACE_NUMBERS.getValue(faceDefinition.face),
            )
        }
        .filter { face: RenderedDiceFace ->
            face.facingCamera > 0.05f
        }
        .sortedBy { face: RenderedDiceFace ->
            face.depth
        }

    val edgeWidth: Float = cubeHalfSize * 0.1f

    fillPaint.pathEffect = cornerEffect
    strokePaint.pathEffect = cornerEffect
    strokePaint.strokeWidth = edgeWidth

    renderedFaces.forEach { face: RenderedDiceFace ->
        reusablePath.apply {
            reset()
            moveTo(
                x = face.corners[0].x,
                y = face.corners[0].y,
            )

            for (index in 1 until face.corners.size) {
                lineTo(
                    x = face.corners[index].x,
                    y = face.corners[index].y,
                )
            }

            close()
        }

        drawIntoCanvas { canvas ->
            fillPaint.color = colors.colorFor(face.face)
            canvas.drawPath(reusablePath, fillPaint)

            strokePaint.color = colors.edgeColor
            canvas.drawPath(reusablePath, strokePaint)
        }

        drawProjectedPips(
            corners = face.corners,
            value = face.number,
            pipColor = colors.pipColor,
            path = reusablePipPath,
        )
    }
}

internal fun DrawScope.drawProjectedPips(
    corners: List<Offset>,
    value: Int,
    pipColor: Color,
    path: Path,
) {
    pipCentersFor(value = value).forEach { center: Offset ->
        drawProjectedPip(
            corners = corners,
            center = center,
            radius = PIP_RADIUS,
            color = pipColor,
            path = path,
        )
    }
}

/** Draws one pip into [path], which is reset first so one path serves every pip of every frame. */
internal fun DrawScope.drawProjectedPip(
    corners: List<Offset>,
    center: Offset,
    radius: Float,
    color: Color,
    path: Path,
) {
    path.reset()

    repeat(times = PIP_SEGMENT_COUNT) { index: Int ->
        val angle: Double = (index.toDouble() / PIP_SEGMENT_COUNT.toDouble()) * FULL_CIRCLE_RADIANS

        val pipPoint = bilinear(
            corners = corners,
            u = center.x + cos(angle).toFloat() * radius,
            v = center.y + sin(angle).toFloat() * radius,
        )

        if (index == 0) {
            path.moveTo(
                x = pipPoint.x,
                y = pipPoint.y,
            )
        } else {
            path.lineTo(
                x = pipPoint.x,
                y = pipPoint.y,
            )
        }
    }

    path.close()

    drawPath(
        path = path,
        color = color,
    )
}
