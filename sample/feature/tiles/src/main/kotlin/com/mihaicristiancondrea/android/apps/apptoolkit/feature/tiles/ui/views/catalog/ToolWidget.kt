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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * A Measure card (the marketing kit's `.mw-widget`): the tool's name, then its own [content].
 * [headerAction] sits at the end of the name's row, as the counter's Reset does.
 */
@Composable
internal fun ToolWidget(tile: ToolkitTile, onOpen: () -> Unit, modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge, color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    headerAction: @Composable (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.largeIncreased),
    spacing: Dp = MaterialTheme.spacing.medium,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(onClick = onOpen, modifier = modifier.animateVisibility(), shape = shape, color = color) {
        Column(Modifier.padding(padding), verticalArrangement = Arrangement.spacedBy(spacing)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(tile.titleResId),
                    modifier = Modifier.weight(1f).padding(start = if (headerAction != null) MaterialTheme.spacing.extraSmall else MaterialTheme.spacing.none),
                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = 22.sp),
                    fontWeight = FontWeight.SemiBold,
                )
                headerAction?.invoke()
            }
            content()
        }
    }
}
