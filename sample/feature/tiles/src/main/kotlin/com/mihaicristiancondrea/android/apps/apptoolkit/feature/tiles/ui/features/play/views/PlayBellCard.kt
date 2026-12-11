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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.views

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.trackToolExposure

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetLabel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetNote
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility

/**
 * Renders the Play Toys section containing the Bell overview card, a tonal card in the Bell's own
 * colours like the Chance cards above it.
 */
@Composable
internal fun PlayBellCard(
    tile: ToolkitTile,
    onOpen: () -> Unit,
) {
    ToolSection(
        title = stringResource(id = R.string.section_toys),
        icon = ToolSymbols.Rounded.Toys,
        modifier = Modifier,
    ) {
        val colors = ToolCardDefaults.colors(accent = tile.accent)
        Surface(
            onClick = onOpen,
            modifier = Modifier
                .fillMaxWidth()
                .trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id)
                .animateVisibility(),
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.container,
            contentColor = colors.onContainer,
        ) {
            Column(
                modifier = Modifier.padding(all = MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WidgetLabel(
                    text = stringResource(id = tile.titleResId),
                    modifier = Modifier.align(alignment = Alignment.Start),
                    color = colors.supporting,
                )
                Box(
                    modifier = Modifier
                        .size(size = 88.dp)
                        .clip(shape = tile.icon.backgroundShape())
                        .background(color = colors.visualContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ToolSymbols.Notifications,
                        contentDescription = null,
                        modifier = Modifier.size(size = 40.dp),
                        tint = colors.accent,
                    )
                }
                WidgetNote(
                    text = stringResource(id = R.string.bell_card_note),
                    color = colors.accent,
                )
            }
        }
    }
}
