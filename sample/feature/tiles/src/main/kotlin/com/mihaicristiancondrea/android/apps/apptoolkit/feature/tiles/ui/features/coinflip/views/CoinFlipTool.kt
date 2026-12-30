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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.views

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.models.CoinSide
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.SmallVerticalSpacer

/** The kit's toss: the coin rises 24 dp and grows to 1.12 by 35% of the spin, then settles. */
@Composable
fun CoinFlipTool(side: CoinSide, flipRequest: Int, onFlip: () -> Unit, compact: Boolean = false) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    var lastRequest by remember { mutableIntStateOf(flipRequest) }
    var flipping by remember { mutableStateOf(false) }
    var rotationTarget by remember { mutableFloatStateOf(if (side == CoinSide.Heads) 0f else 180f) }
    var rotationStart by remember { mutableFloatStateOf(rotationTarget) }

    LaunchedEffect(flipRequest) {
        if (flipRequest != lastRequest) {
            lastRequest = flipRequest
            flipping = true
            rotationStart = rotationTarget
            rotationTarget += 1800f + (((if (side == CoinSide.Heads) 0f else 180f) - rotationTarget % 360f + 360f) % 360f)
        }
    }

    val rotationState = animateFloatAsState(
        targetValue = rotationTarget,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "coin-rotation",
        finishedListener = { flipping = false; if (flipRequest > 0) if (view.hasWindowFocus()) haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    )

    val density = LocalDensity.current
    val maxLiftPx = with(density) { -24.dp.toPx() }

    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Coin(
            rotationY = { rotationState.value },
            diameter = if (compact) 88.dp else 120.dp,
            modifier = Modifier
                .clickable(
                    interactionSource = null,
                    indication = null,
                    enabled = !flipping,
                    onClickLabel = stringResource(R.string.tool_coin_flip_action),
                    role = Role.Button,
                    onClick = onFlip,
                )
                .graphicsLayer {
                    val rotation = rotationState.value
                    val progress = if (rotationTarget == rotationStart) 1f else ((rotation - rotationStart) / (rotationTarget - rotationStart)).coerceIn(0f, 1f)
                    val lift = if (progress < 0.35f) progress / 0.35f else (1f - progress) / 0.65f
                    val scale = 1f + 0.12f * lift
                    this.scaleX = scale
                    this.scaleY = scale
                    this.translationY = maxLiftPx * lift
                }
        )

        if (!compact) Text(
            text = if (flipping) {
                stringResource(id = R.string.tool_coin_flip_waiting)
            } else {
                stringResource(
                    id = when (side) {
                        CoinSide.Heads -> R.string.tile_service_heads
                        CoinSide.Tails -> R.string.tile_service_tails
                    },
                )
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (!compact) SmallVerticalSpacer()

        if (!compact) GeneralButton(
            onClick = {
                if (!flipping) {
                    onFlip()
                }
            },
            enabled = !flipping,
            measurements = ButtonMeasurements.Medium,
            icon = IconSource.Vector(imageVector = ToolSymbols.PlayArrow),
            label = stringResource(id = R.string.tool_coin_flip_action),
        )
    }
}
