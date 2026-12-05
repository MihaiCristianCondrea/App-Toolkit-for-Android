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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.R
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation

/**
 * What an ad slot draws in `@Preview` and in the layout inspector, where no ad can load.
 */
@Composable
internal fun NativeAdPlaceholder(
    presentation: NativeAdPresentation,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    showContainer: Boolean = true,
    containerColor: Color = Color.Unspecified,
) {
    NativeAdSurface(
        modifier = modifier,
        shape = shape,
        showContainer = showContainer,
        containerColor = containerColor,
    ) {
        Box(
            modifier = if (presentation is NativeAdPresentation.Grid) {
                Modifier.fillMaxSize()
            } else {
                Modifier.fillMaxWidth()
            }.padding(all = MaterialTheme.spacing.large),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(id = R.string.sponsored_ad_label_plain),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
