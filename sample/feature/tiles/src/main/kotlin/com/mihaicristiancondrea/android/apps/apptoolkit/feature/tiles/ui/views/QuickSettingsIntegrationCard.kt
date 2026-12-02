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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle

@Composable
internal fun QuickSettingsIntegrationCard(
    tile: ToolkitTile,
    hasAddAction: Boolean,
    onAddTile: () -> Unit,
) {
    val isAdded = tile.status == ToolkitTileStatus.Added

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        val outer = MaterialTheme.shapes.extraLarge
        val inner = MaterialTheme.shapes.small
        val infoShape = outer.copy(
            bottomStart = inner.bottomStart,
            bottomEnd = inner.bottomEnd,
        )
        val actionShape = outer.copy(
            topStart = inner.topStart,
            topEnd = inner.topEnd,
        )

        val containerColor = MaterialTheme.colorScheme.secondaryContainer
        val contentColor = MaterialTheme.colorScheme.onSecondaryContainer

        Surface(
            shape = if (hasAddAction && !isAdded) infoShape else outer,
            color = containerColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = ToolSymbols.Widgets,
                    contentDescription = null,
                )
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraTiny)) {
                    val title = if (isAdded) {
                        stringResource(id = R.string.tool_status_added_title)
                    } else {
                        stringResource(id = R.string.tiles_qs_integration_title)
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                    )

                    val description = if (isAdded) {
                        stringResource(id = R.string.tool_status_added_summary)
                    } else {
                        stringResource(id = R.string.tiles_qs_integration_summary_format, stringResource(id = tile.titleResId))
                    }

                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.8f)
                    )
                }
            }
        }

        if (hasAddAction && !isAdded) {
            GeneralButton(
                style = GeneralButtonStyle.Tonal,
                modifier = Modifier.fillMaxWidth(),
                measurements = ButtonMeasurements.Medium,
                onClick = onAddTile,
                label = stringResource(id = R.string.tiles_add_to_qs),
                icon = ToolkitIcon.Vector(ToolSymbols.Add),
                shape = actionShape,
                containerColor = containerColor,
                contentColor = contentColor,
            )
        }
    }
}
