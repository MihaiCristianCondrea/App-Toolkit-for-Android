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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.styles.HolidayGreetingStyle
import kotlin.math.roundToInt

/**
 * Lays the card out: [header] at the top and [actions] at the bottom, over the illustration,
 * which keeps its whole aspect ratio at the card's width. The art is a portrait scene whose sky
 * and ground run on above and below its middle band, the scene itself; that band is centred
 * between the text and the buttons, and the sky and ground continue under them. Where the card is
 * taller still, it continues the art's top and bottom edges. The card is at least
 * [preferredHeight], and grows when the text and buttons need more, always leaving most of the
 * scene in view.
 *
 * The art is decorative, since the title and message say what it shows. It fills its slot with
 * `ContentScale.FillBounds`: the slot already has the art's aspect ratio, and `Fit` would leave a
 * pixel of background beside it when the height rounds down.
 */
@Composable
internal fun HolidayGreetingLayout(
    style: HolidayGreetingStyle,
    preferredHeight: Dp,
    minVisibleArt: Float,
    header: @Composable () -> Unit,
    actions: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val preferredHeightPx = with(density) { preferredHeight.roundToPx() }
    Layout(
        contents = listOf(
            { Box(Modifier.background(style.topEdge)) },
            {
                Image(
                    painter = painterResource(style.illustration),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                )
            },
            header,
            actions,
        ),
    ) { (topFill, art, head, act), constraints ->
        val width = constraints.maxWidth
        val fullWidth = Constraints(minWidth = width, maxWidth = width)
        val headPlaceable = head.first().measure(fullWidth)
        val actPlaceable = act.first().measure(fullWidth)
        // The illustrations are drawn on a 360 by 480 viewport. Their scene, the middle band, starts
        // 140 units down and is 200 units tall, with sky above it and ground below.
        val artHeight = (width / (360f / 480f)).roundToInt()
        val artPlaceable = art.first().measure(Constraints.fixed(width, artHeight))
        val sceneTop = (artHeight * (140f / 480f)).roundToInt()
        val sceneHeight = (artHeight * (200f / 480f)).roundToInt()
        val minArtGap = (sceneHeight * minVisibleArt).roundToInt()
        val height = maxOf(
            preferredHeightPx,
            headPlaceable.height + actPlaceable.height + minArtGap,
            constraints.minHeight,
        )
        val gap = height - headPlaceable.height - actPlaceable.height
        val artTop = headPlaceable.height + (gap - sceneHeight) / 2 - sceneTop
        val topFillPlaceable = topFill.first().measure(Constraints.fixed(width, (artTop + 1).coerceAtLeast(0)))
        layout(width, height) {
            topFillPlaceable.place(0, 0)
            artPlaceable.place(0, artTop)
            headPlaceable.place(0, 0)
            actPlaceable.place(0, height - actPlaceable.height)
        }
    }
}
