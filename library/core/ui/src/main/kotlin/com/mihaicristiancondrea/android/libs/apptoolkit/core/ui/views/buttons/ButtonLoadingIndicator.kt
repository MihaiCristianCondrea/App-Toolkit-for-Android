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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonLoadingStyle

/**
 * The indicator that takes a button's icon slot while it loads.
 *
 * The stroke and the wavelength follow [size], so the ring keeps its proportions in every button
 * size. Material's rings are accessibility nodes of their own, so theirs is replaced with one the
 * button merges: TalkBack reads the button itself as in progress, in the device's language.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ButtonLoadingIndicator(
    style: ButtonLoadingStyle,
    size: Dp,
    color: Color,
    contentDescription: String? = null,
) {
    val modifier = Modifier
        .size(size = size)
        .clearAndSetSemantics {
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            if (contentDescription != null) this.contentDescription = contentDescription
        }
    val strokeWidth = size / 9
    val trackColor = color.copy(alpha = color.alpha * 0.24f)
    when (style) {
        ButtonLoadingStyle.Wavy -> {
            val density = LocalDensity.current
            val stroke = remember(density, strokeWidth) {
                Stroke(width = with(density) { strokeWidth.toPx() }, cap = StrokeCap.Round, join = StrokeJoin.Round)
            }
            CircularWavyProgressIndicator(
                modifier = modifier,
                color = color,
                trackColor = trackColor,
                stroke = stroke,
                trackStroke = stroke,
                gapSize = strokeWidth,
                wavelength = size * 0.42f,
            )
        }

        ButtonLoadingStyle.Smooth -> CircularProgressIndicator(
            modifier = modifier,
            color = color,
            strokeWidth = strokeWidth,
            trackColor = trackColor,
            strokeCap = StrokeCap.Round,
            gapSize = strokeWidth,
        )
    }
}
