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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme.thumbnails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.ExtraSmallVerticalSpacer

/**
 * A small screen of the app in the given colours: a search field and three rows on a phone cut off at the
 * bottom.
 *
 * @param surface Colour of the field and the rows. A light one gets a light phone around it.
 * @param line Colour of the lines that stand for text.
 */
@Composable
fun MiniUiThumbnail(
    background: Brush,
    surface: Color,
    line: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val deviceShape = MaterialTheme.shapes.largeIncreased.copy(
        bottomStart = ZeroCornerSize,
        bottomEnd = ZeroCornerSize,
    )

    val screenShape = RoundedCornerShape(
        topStart = 14.dp,
        topEnd = 14.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    )

    val isLight = surface.luminance() > 0.5f
    val deviceBodyColor = if (isLight) {
        Color.White.copy(alpha = 0.64f)
    } else {
        Color.Black.copy(alpha = 0.32f)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        shape = deviceShape,
        color = deviceBodyColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = MaterialTheme.spacing.extraSmall,
                    end = MaterialTheme.spacing.extraSmall,
                    top = MaterialTheme.spacing.extraSmall,
                    bottom = MaterialTheme.spacing.none,
                )
                .clip(screenShape)
                .background(background)
                .padding(MaterialTheme.spacing.extraSmall),
        ) {
            ExtraSmallVerticalSpacer()
            PreviewPill(
                surface = surface,
                line = line,
                modifier = Modifier.height(12.dp)
            )
            ExtraSmallVerticalSpacer()
            PreviewRowItem(surface = surface, line = line, accent = accent)
            ExtraSmallVerticalSpacer()
            PreviewRowItem(surface = surface, line = line, accent = accent)
            ExtraSmallVerticalSpacer()
            PreviewRowItem(surface = surface, line = line, accent = accent, trailingDot = true)
        }
    }
}
