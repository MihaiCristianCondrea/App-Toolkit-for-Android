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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.toolCorners
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetLabel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility

/**
 * Full-width Quick Tools card previewing the active Material color scheme's three accent roles and
 * their containers as a connected swatch strip on the card's visual container. The card itself keeps the
 * tool's own tonal colours, so the strip is the only part that follows the host scheme.
 */
@Composable
internal fun MaterialColorsCard(
    tile: ToolkitTile,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = ToolCardDefaults.colors(accent = tile.accent)
    val strip: List<Color> = listOf(
        scheme.primary,
        scheme.primaryContainer,
        scheme.secondary,
        scheme.secondaryContainer,
        scheme.tertiary,
        scheme.tertiaryContainer,
    )
    Surface(
        onClick = onOpen,
        modifier = modifier
            .fillMaxWidth()
            .animateVisibility(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.container,
        contentColor = colors.onContainer,
    ) {
        Column(
            modifier = Modifier.padding(
                start = MaterialTheme.spacing.large,
                end = MaterialTheme.spacing.large,
                top = MaterialTheme.spacing.large,
                bottom = MaterialTheme.spacing.largeIncreased,
            ),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.medium),
        ) {
            WidgetLabel(text = stringResource(id = tile.titleResId), color = colors.supporting)
            // The strip sits on the card's visual container: the tool theme's secondary container is the
            // gold card itself, so on the bare card that swatch would vanish. The frame's corners stay
            // concentric with the swatches' 28 dp ends, and the inset matches the gaps between them.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape = RoundedCornerShape(size = 28.dp + MaterialTheme.spacing.extraSmall))
                    .background(color = colors.visualContainer)
                    .padding(all = MaterialTheme.spacing.extraSmall)
                    .height(height = 56.dp),
                horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
            ) {
                strip.forEachIndexed { index, color ->
                    Box(
                        modifier = Modifier
                            .weight(weight = 1f)
                            .fillMaxHeight()
                            .clip(shape = toolCorners(index = index, size = strip.size))
                            .background(color = color),
                    )
                }
            }
            Text(
                text = stringResource(id = R.string.widget_colors_note),
                modifier = Modifier.padding(start = MaterialTheme.spacing.extraSmall),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.supporting,
            )
        }
    }
}
