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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified

/**
 * Compose container for a loaded native ad. Composed only after an ad is available to avoid
 * leaving an empty card when loading fails.
 *
 * @param shape Container shape applied directly to the [Card].
 * @param showContainer `false` leaves the surface to the host.
 * @param containerColor [Color.Unspecified] uses Material card defaults; set a color to match a
 * custom host surface.
 */
@Composable
internal fun NativeAdSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    showContainer: Boolean = true,
    containerColor: Color = Color.Unspecified,
    content: @Composable () -> Unit,
) {
    if (!showContainer) {
        Box(modifier = modifier) { content() }
        return
    }

    val colors = if (containerColor.isSpecified) {
        CardDefaults.cardColors(containerColor = containerColor)
    } else {
        CardDefaults.cardColors()
    }

    Card(
        modifier = modifier,
        shape = shape,
        colors = colors,
    ) {
        content()
    }
}
