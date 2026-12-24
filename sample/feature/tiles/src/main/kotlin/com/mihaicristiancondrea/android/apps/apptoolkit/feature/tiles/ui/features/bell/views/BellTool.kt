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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.BellAnimationConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.constants.BellStrikeConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.models.BellWaveRingSpec
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.states.BellToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.transformers.bellAngle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.transformers.bellCookieScale
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.transformers.bellWaveRipple
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toolAccentOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellMotion
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

@Composable
internal fun BellTool(state: BellToolUiState, onRing: () -> Unit) {
    val ringingDescription = stringResource(id = R.string.bell_ringing)
    val motionScale = LocalShellMotion.current.durationScale
    var angle by remember { mutableFloatStateOf(value = 0f) }
    var cookieScale by remember { mutableFloatStateOf(value = 1f) }
    var waveElapsed by remember { mutableFloatStateOf(value = -1f) }
    var waveDirection by remember { mutableIntStateOf(value = 1) }
    var staticWaves by remember { mutableStateOf(value = false) }
    var ringing by remember { mutableStateOf(value = false) }
    LaunchedEffect(state.strike, motionScale) {
        if (state.strike == 0) {
            angle = 0f
            cookieScale = 1f
            waveElapsed = -1f
            staticWaves = false
            ringing = false
            return@LaunchedEffect
        }
        ringing = true
        val reduceMotion = motionScale == 0f || coroutineContext[MotionDurationScale]?.scaleFactor == 0f
        if (reduceMotion) {
            angle = 0f
            cookieScale = 1f
            waveElapsed = -1f
            staticWaves = true
            delay(duration = (BellAnimationConstants.SAMPLE_DURATION_MS / state.playbackRate).toLong().milliseconds)
        } else {
            staticWaves = false
            val direction = if (state.strike % 2 == 0) -1 else 1
            waveDirection = direction
            val startAngle = angle
            val startCookieScale = cookieScale
            val startNanos = withFrameNanos { it }
            var elapsed: Float
            do {
                elapsed = withFrameNanos { ((it - startNanos) / 1_000_000f).coerceAtLeast(0f) } * state.playbackRate
                waveElapsed = elapsed
                angle = bellAngle(elapsed = elapsed, direction = direction, startAngle = startAngle)
                cookieScale = bellCookieScale(elapsed = elapsed, startScale = startCookieScale)
            } while (elapsed < BellAnimationConstants.SAMPLE_DURATION_MS)
        }
        angle = 0f
        cookieScale = 1f
        waveElapsed = -1f
        staticWaves = false
        ringing = false
    }

    val visual: @Composable () -> Unit = {
        BellFace(
            angle = { angle },
            cookieScale = { cookieScale },
            waveElapsed = { waveElapsed },
            waveDirection = { waveDirection },
            staticWaves = { staticWaves },
            modifier = Modifier.semantics {
                if (!state.audioFailed && ringing) {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = ringingDescription
                }
            },
        )
    }
    val action: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            GeneralButton(
                onClick = onRing,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.audioReady,
                measurements = ButtonMeasurements.Medium,
                label = stringResource(id = R.string.bell_ring),
            )
            if (state.audioFailed) {
                Text(
                    text = stringResource(id = R.string.bell_audio_unavailable),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth >= 420.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLargeCompact),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) { visual() }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) { action(Modifier.widthIn(max = 240.dp)) }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                visual()
                action(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun BellFace(
    angle: () -> Float,
    cookieScale: () -> Float,
    waveElapsed: () -> Float,
    waveDirection: () -> Int,
    staticWaves: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = ToolCardDefaults.colors(accent = toolAccentOf(toolId = ToolkitTileIds.BELL))
    Box(
        modifier = modifier.widthIn(max = 236.dp).fillMaxWidth().height(176.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .graphicsLayer {
                    val scale = cookieScale()
                    scaleX = scale
                    scaleY = scale
                }
                .background(
                    color = colors.accentContainer.copy(alpha = .52f).compositeOver(MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = ToolkitTileIcon.Bell.backgroundShape(),
                ),
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (staticWaves()) {
                for (ring in BellStrikeConstants.WAVE_RINGS) {
                    drawWaveArcPair(
                        ring = ring,
                        scale = 1f,
                        strokeWidthDp = ring.staticStrokeDp,
                        color = colors.accent,
                        leftAlpha = ring.staticAlpha,
                        rightAlpha = ring.staticAlpha,
                    )
                }
                return@Canvas
            }
            val elapsed = waveElapsed()
            if (elapsed < 0f) return@Canvas
            val direction = waveDirection()
            for (ring in BellStrikeConstants.WAVE_RINGS) {
                for (index in BellStrikeConstants.IMPACTS.indices) {
                    val ripple = bellWaveRipple(
                        elapsed = elapsed,
                        impactIndex = index,
                        outer = ring.outer,
                    )
                    if (ripple.alpha <= BellAnimationConstants.WAVE_VISIBILITY_EPSILON) continue
                    val leadsLeft = direction * BellStrikeConstants.IMPACTS[index].angle > 0f
                    drawWaveArcPair(
                        ring = ring,
                        scale = ripple.scale,
                        strokeWidthDp = ripple.strokeWidthDp,
                        color = colors.accent,
                        leftAlpha = ripple.alpha * if (leadsLeft) 1f else BellAnimationConstants.TRAILING_SIDE_ALPHA,
                        rightAlpha = ripple.alpha * if (leadsLeft) BellAnimationConstants.TRAILING_SIDE_ALPHA else 1f,
                    )
                }
            }
        }
        Icon(
            imageVector = ToolSymbols.NotificationsFilled,
            contentDescription = null,
            modifier = Modifier.size(90.dp).graphicsLayer {
                rotationZ = angle()
                transformOrigin = TransformOrigin(.5f, .18f)
            },
            tint = colors.accent,
        )
    }
}

private fun DrawScope.drawWaveArcPair(
    ring: BellWaveRingSpec,
    scale: Float,
    strokeWidthDp: Float,
    color: Color,
    leftAlpha: Float,
    rightAlpha: Float,
) {
    val width = size.width * ring.widthFraction * scale
    val height = size.height * ring.heightFraction * scale
    val topLeft = Offset(x = (size.width - width) / 2f, y = (size.height - height) / 2f)
    val arcSize = Size(width = width, height = height)
    val stroke = Stroke(width = strokeWidthDp.dp.toPx(), cap = StrokeCap.Round)
    val halfSweep = ring.sweepAngle / 2f
    drawArc(
        color = color.copy(alpha = rightAlpha),
        startAngle = -halfSweep,
        sweepAngle = ring.sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = stroke,
    )
    drawArc(
        color = color.copy(alpha = leftAlpha),
        startAngle = 180f - halfSweep,
        sweepAngle = ring.sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = stroke,
    )
}
