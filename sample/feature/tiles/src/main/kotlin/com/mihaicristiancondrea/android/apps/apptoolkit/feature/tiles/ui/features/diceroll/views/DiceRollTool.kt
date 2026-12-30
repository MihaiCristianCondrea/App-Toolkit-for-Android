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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.MAX_DICE_VALUE
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.MIN_DICE_VALUE
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.ROLL_DURATION_MILLIS
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.mappers.targetAnglesFor
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.transformers.nextSettledAngle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.ExtraLargeVerticalSpacer
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** No ripple: a rectangle of ink spreading over the die looked wrong. The roll is the feedback. */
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
