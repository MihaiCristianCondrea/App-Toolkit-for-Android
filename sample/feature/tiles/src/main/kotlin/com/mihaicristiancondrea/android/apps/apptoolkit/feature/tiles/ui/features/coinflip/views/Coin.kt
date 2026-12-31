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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.styles.CoinPaint
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * The kit's coin (`.chance-coin` in marketing/ui/src/kit/kit.css): a 10 dp thick disc, heads on the
 * primary container and tails on the secondary container, each ringed with 4 dp of primary at 25%,
 * between them a rim of primary mixed 45% into the primary container.
 *
 * It is drawn as the kit's 3D transform projects it rather than flipped as a flat layer: each face is
 * the circle squeezed by the cosine of the turn and pushed sideways by half the thickness times the
 * sine, and the rim is the hull between the two, so the coin keeps its edge when it turns side-on.
 */
@Composable
internal fun Coin(
    rotationY: Float,
    diameter: Dp,
    modifier: Modifier = Modifier
) = Coin(rotationY = { rotationY }, diameter = diameter, modifier = modifier)

/**
 * - The coin is 10 dp thick, with the face nearer the viewer at half the thickness along the coin's
 *   axis.
 * - The rim is both faces' outlines and the band between them.
 * - The face turned towards the viewer, squeezed as the turn projects it. Edge-on there is only
 *   rim.
 */
@Composable
internal fun Coin(
    rotationY: () -> Float,
    diameter: Dp,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val rimColor = lerp(scheme.primaryContainer, scheme.primary, 0.45f)
    val ringColor = scheme.primary.copy(alpha = 0.25f)
    val heads = CoinPaint(scheme.primaryContainer, scheme.onPrimaryContainer, painterResource(R.drawable.ic_coin_heads))
    val tails = CoinPaint(scheme.secondaryContainer, scheme.onSecondaryContainer, painterResource(R.drawable.ic_coin_tails))
    val iconSize = if (diameter < 120.dp) 48.dp else 64.dp

    Canvas(modifier.size(diameter)) {
        val radians = Math.toRadians(rotationY().toDouble())
        val cos = cos(radians).toFloat()
        val sin = sin(radians).toFloat()
        val radius = size.minDimension / 2f
        val halfThickness = 10.dp.toPx() / 2f
        val frontOffset = halfThickness * sin
        val squeeze = abs(cos)

        val left = center.x - abs(frontOffset)
        val right = center.x + abs(frontOffset)
        drawRect(rimColor, topLeft = Offset(left, center.y - radius), size = Size(right - left, radius * 2f))
        for (x in floatArrayOf(left, right)) {
            drawOval(rimColor, topLeft = Offset(x - radius * squeeze, center.y - radius), size = Size(radius * squeeze * 2f, radius * 2f))
        }

        if (squeeze < 0.06f) return@Canvas
        val face = if (cos >= 0f) heads else tails
        val faceCenter = Offset(center.x + if (cos >= 0f) frontOffset else -frontOffset, center.y)
        withTransform({ scale(squeeze, 1f, pivot = faceCenter) }) {
            drawCircle(face.container, radius, faceCenter)
            val ring = 4.dp.toPx()
            drawCircle(ringColor, radius - ring / 2f, faceCenter, style = Stroke(ring))
            val icon = iconSize.toPx()
            translate(faceCenter.x - icon / 2f, faceCenter.y - icon / 2f) {
                with(face.icon) { draw(Size(icon, icon), colorFilter = ColorFilter.tint(face.content)) }
            }
        }
    }
}
