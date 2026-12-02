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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.toolCorners
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/** Material Colors shows the scheme it previews: the three accents and their containers, in one bento strip. */
@Composable
internal fun MaterialColorsCard(tile: ToolkitTile, onOpen: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val strip: List<Color> = listOf(
        scheme.primary, scheme.primaryContainer, scheme.secondary,
        scheme.secondaryContainer, scheme.tertiary, scheme.tertiaryContainer,
    )
    Surface(onClick = onOpen, modifier = Modifier.fillMaxWidth().animateVisibility(), shape = MaterialTheme.shapes.extraLarge, color = scheme.surfaceContainerHigh) {
        Column(
            modifier = Modifier.padding(
                start = MaterialTheme.spacing.large,
                end = MaterialTheme.spacing.large,
                top = MaterialTheme.spacing.large,
                bottom = MaterialTheme.spacing.largeIncreased,
            ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            WidgetLabel(stringResource(tile.titleResId))
            Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                strip.forEachIndexed { index, color ->
                    Box(Modifier.weight(1f).fillMaxHeight().clip(toolCorners(index, strip.size)).background(color))
                }
            }
            Text(
                text = stringResource(R.string.widget_colors_note),
                modifier = Modifier.padding(start = MaterialTheme.spacing.extraSmall),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}
