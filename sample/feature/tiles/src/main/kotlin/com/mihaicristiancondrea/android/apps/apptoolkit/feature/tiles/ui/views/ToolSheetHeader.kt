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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeHorizontalSpacer

/**
 * A tool's badge, name and summary, with the button that closes it.
 *
 * @param stackedWidth Puts the name and the summary under the badge, at most this wide, for a place too
 * narrow for one row.
 */
@Composable
internal fun ToolSheetHeader(
    tile: ToolkitTile,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    stackedWidth: Dp? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TileIconBadge(icon = tile.icon, accent = tile.accent, size = 64.dp, iconSize = 32.dp)
            if (stackedWidth != null) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                LargeHorizontalSpacer()
                ToolSheetTitle(tile = tile, modifier = Modifier.weight(1f))
            }
            GeneralButton(
                style = GeneralButtonStyle.Text,
                onClick = onClose,
                icon = IconSource.Vector(ToolSymbols.Close),
                contentDescription = stringResource(id = R.string.tool_dialog_close_content_description),
                modifier = Modifier.testTag("tool_sheet_close"),
            )
        }
        if (stackedWidth != null) {
            ToolSheetTitle(tile = tile, modifier = Modifier.padding(top = MaterialTheme.spacing.medium).widthIn(max = stackedWidth))
        }
    }
}

@Composable
private fun ToolSheetTitle(tile: ToolkitTile, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraTiny),
    ) {
        Text(
            text = stringResource(id = tile.titleResId),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(id = tile.summaryResId),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
