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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.ui.semantics.Role
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.CAMERA_DISTANCE
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.CORNER_RADIUS_FRACTION
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.CUBE_HALF_SIZE_FRACTION
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.FULL_CIRCLE_RADIANS
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.FULL_ROTATION_DEGREES
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.MAX_DICE_VALUE
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.MIN_DICE_VALUE
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.PIP_RADIUS
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.PIP_SEGMENT_COUNT
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.ROLL_DURATION_MILLIS
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.DiceCubeFace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.DiceFaceDefinition
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.Vec3
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.ExtraLargeVerticalSpacer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun DiceRollTool(
    modifier: Modifier = Modifier,
    result: Int,
    rollRequest: Int,
    onRoll: () -> Unit,
    compact: Boolean = false,
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    var displayedResult: Int by remember { mutableIntStateOf(result) }
    var lastRequest by remember { mutableIntStateOf(rollRequest) }
    var rolling: Boolean by remember { mutableStateOf(false) }

    val rotationX = remember { Animatable(targetAnglesFor(displayedResult).first) }
    val rotationY = remember { Animatable(targetAnglesFor(displayedResult).second) }
    val rotationZ = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val translationY = remember { Animatable(0f) }

    LaunchedEffect(rollRequest) {
        if (rollRequest == lastRequest) return@LaunchedEffect
        lastRequest = rollRequest

        rolling = true

        val finalResult: Int = result.coerceIn(
            minimumValue = MIN_DICE_VALUE,
            maximumValue = MAX_DICE_VALUE,
        )

        val (targetX, targetY) = targetAnglesFor(finalResult)

        coroutineScope {
            launch {
                rotationX.animateTo(
                    targetValue = nextSettledAngle(
                        currentValue = rotationX.value,
                        extraTurns = 3,
                        settledDegrees = targetX,
                    ),
                    animationSpec = tween(
                        durationMillis = ROLL_DURATION_MILLIS,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }

            launch {
                rotationY.animateTo(
                    targetValue = nextSettledAngle(
                        currentValue = rotationY.value,
                        extraTurns = 4,
                        settledDegrees = targetY,
                    ),
                    animationSpec = tween(
                        durationMillis = ROLL_DURATION_MILLIS,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }

            launch {
                rotationZ.animateTo(
                    targetValue = nextSettledAngle(
                        currentValue = rotationZ.value,
                        extraTurns = 5,
                        settledDegrees = 0f,
                    ),
                    animationSpec = tween(
                        durationMillis = ROLL_DURATION_MILLIS,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }

            launch {
                scale.animateTo(
                    targetValue = 0.88f,
                    animationSpec = tween(durationMillis = 140),
                )

                scale.animateTo(
                    targetValue = 1.06f,
                    animationSpec = tween(
                        durationMillis = 560,
                        easing = FastOutSlowInEasing,
                    ),
                )

                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 180),
                )
            }

            launch {
                translationY.animateTo(
                    targetValue = -88f,
                    animationSpec = tween(
                        durationMillis = 280,
                        easing = FastOutSlowInEasing,
                    ),
                )

                translationY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = 540,
                        easing = FastOutSlowInEasing,
                    ),
                )

                translationY.animateTo(
                    targetValue = -7f,
                    animationSpec = tween(durationMillis = 70),
                )

                translationY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 90),
                )
            }
        }

        if (view.hasWindowFocus()) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        displayedResult = finalResult
        rolling = false
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MaterialProceduralDice3D(
            value = displayedResult,
            rotationX = { rotationX.value },
            rotationY = { rotationY.value },
            rotationZ = { rotationZ.value },
            modifier = Modifier
                .size(if (compact) 118.dp else 150.dp)
                // No ripple: a rectangle of ink spreading over the die looked wrong. The roll is the feedback.
                .clickable(
                    interactionSource = null,
                    indication = null,
                    enabled = !rolling,
                    onClickLabel = stringResource(R.string.tool_dice_roll_action),
                    role = Role.Button,
                    onClick = onRoll,
                )
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.translationY = translationY.value
                },
        )

        if (!compact) ExtraLargeVerticalSpacer()

        if (!compact) GeneralButton(
            onClick = {
                if (!rolling) {
                    onRoll()
                }
            },
            enabled = !rolling,
            measurements = ButtonMeasurements.Medium,
            icon = IconSource.Vector(imageVector = ToolSymbols.PlayArrow),
            label = stringResource(id = R.string.tool_dice_roll_action),
        )
    }
}

/**
 * Draws the die at the given rotations.
 *
 * The rotations are read only while drawing, so a roll redraws the die on each frame without
 * recomposing it or the button below it.
 */
@Composable
private fun MaterialProceduralDice3D(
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
            // Depends only on the size, so it is built when the size changes, not on every frame.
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

private fun DrawScope.drawProceduralDiceCube(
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

    val renderedFaces: List<RenderedDiceFace> = DiceFaceDefinitions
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
                number = ConstantFaceNumbers.getValue(faceDefinition.face),
            )
        }
        .filter { face: RenderedDiceFace ->
            face.facingCamera > 0.05f // Filter out extremely thin/back faces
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

private fun DrawScope.drawProjectedPips(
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
private fun DrawScope.drawProjectedPip(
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

private fun pipCentersFor(value: Int): List<Offset> {
    // The centres of the kit's 3 x 3 pip grid: 16 px of padding and 5 px gaps on an 86 px face.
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

internal val ConstantFaceNumbers = mapOf(
    DiceCubeFace.Top to 1,
    DiceCubeFace.Bottom to 6,
    DiceCubeFace.Front to 2,
    DiceCubeFace.Back to 5,
    DiceCubeFace.Right to 3,
    DiceCubeFace.Left to 4,
)

private fun ProceduralDiceColors.colorFor(face: DiceCubeFace): Color {
    return when (face) {
        DiceCubeFace.Front,
        DiceCubeFace.Back -> frontFaceColor

        DiceCubeFace.Left,
        DiceCubeFace.Right -> sideFaceColor

        DiceCubeFace.Top,
        DiceCubeFace.Bottom -> topFaceColor
    }
}

private fun Vec3.rotate(
    rotationX: Double,
    rotationY: Double,
    rotationZ: Double,
): Vec3 {
    val cosX = cos(rotationX).toFloat()
    val sinX = sin(rotationX).toFloat()
    val cosY = cos(rotationY).toFloat()
    val sinY = sin(rotationY).toFloat()
    val cosZ = cos(rotationZ).toFloat()
    val sinZ = sin(rotationZ).toFloat()

    var rotatedX = x
    var rotatedY = y * cosX - z * sinX
    var rotatedZ = y * sinX + z * cosX

    val afterYRotationX = rotatedX * cosY + rotatedZ * sinY
    val afterYRotationZ = -rotatedX * sinY + rotatedZ * cosY

    rotatedX = afterYRotationX
    rotatedZ = afterYRotationZ

    val afterZRotationX = rotatedX * cosZ - rotatedY * sinZ
    val afterZRotationY = rotatedX * sinZ + rotatedY * cosZ

    rotatedX = afterZRotationX
    rotatedY = afterZRotationY

    return Vec3(
        x = rotatedX,
        y = rotatedY,
        z = rotatedZ,
    )
}

private fun Vec3.project(
    center: Offset,
    cubeHalfSize: Float,
): Offset {
    val perspective: Float = CAMERA_DISTANCE / (CAMERA_DISTANCE - z)

    return Offset(
        x = center.x + x * cubeHalfSize * perspective,
        y = center.y + y * cubeHalfSize * perspective,
    )
}

private fun bilinear(
    corners: List<Offset>,
    u: Float,
    v: Float,
): Offset {
    val top = lerp(
        start = corners[0],
        end = corners[1],
        fraction = u,
    )

    val bottom = lerp(
        start = corners[3],
        end = corners[2],
        fraction = u,
    )

    return lerp(
        start = top,
        end = bottom,
        fraction = v,
    )
}

private fun lerp(
    start: Offset,
    end: Offset,
    fraction: Float,
): Offset {
    return Offset(
        x = start.x + (end.x - start.x) * fraction,
        y = start.y + (end.y - start.y) * fraction,
    )
}

private fun nextSettledAngle(
    currentValue: Float,
    extraTurns: Int,
    settledDegrees: Float,
): Float {
    val normalizedCurrent: Float = normalizedDegrees(currentValue)
    val deltaToSettled: Float = normalizedDegrees(settledDegrees - normalizedCurrent)

    return currentValue + extraTurns * FULL_ROTATION_DEGREES + deltaToSettled
}

private fun normalizedDegrees(value: Float): Float {
    return ((value % FULL_ROTATION_DEGREES) + FULL_ROTATION_DEGREES) % FULL_ROTATION_DEGREES
}

private fun Float.toRadians(): Double {
    return this.toDouble() * PI / 180.0
}

private data class ProceduralDiceColors(
    val frontFaceColor: Color,
    val sideFaceColor: Color,
    val topFaceColor: Color,
    val edgeColor: Color,
    val pipColor: Color,
)

private data class RenderedDiceFace(
    val face: DiceCubeFace,
    val corners: List<Offset>,
    val facingCamera: Float,
    val depth: Float,
    val number: Int,
)

internal val DiceFaceDefinitions: List<DiceFaceDefinition> = listOf(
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
