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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.styles.MeasureWidgetTitleStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolCardColors
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility

/**
 * Measure workspace card matching `.mw-widget` in `marketing/ui`: renders the tool title with an
 * optional trailing [headerAction], followed by tool-specific [content], on the tool's tonal
 * [colors].
 */
@Composable
internal fun MeasureWidget(
    tile: ToolkitTile,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    colors: ToolCardColors = ToolCardDefaults.colors(accent = tile.accent),
    headerAction: @Composable (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(
        horizontal = MaterialTheme.spacing.large,
        vertical = MaterialTheme.spacing.largeIncreased,
    ),
    spacing: Dp = MaterialTheme.spacing.medium,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        onClick = onOpen,
        modifier = modifier.animateVisibility(),
        shape = shape,
        color = colors.container,
        contentColor = colors.onContainer,
    ) {
        Column(
            modifier = Modifier.padding(paddingValues = padding),
            verticalArrangement = Arrangement.spacedBy(space = spacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = tile.titleResId),
                    modifier = Modifier
                        .weight(weight = 1f)
                        .padding(
                            start = if (headerAction != null) {
                                MaterialTheme.spacing.extraSmall
                            } else {
                                MaterialTheme.spacing.none
                            },
                        ),
                    style = MeasureWidgetTitleStyle,
                )
                headerAction?.invoke()
            }
            content()
        }
    }
}
