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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolSheetVisit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toolAccentOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeHorizontalSpacer

/**
 * Full-height expanded tool sheet that previews the current app and Android Material You palettes.
 *
 * When [selected] is given, as from a Paint Chips widget chip, the sheet scrolls to that system
 * colour, outlines its swatch and reports the opening with `widget` as its analytics source. When
 * [selected] is updated while the sheet is already open, the list scrolls to the new selection in
 * place.
 *
 * @param onClose Called when the sheet is dismissed via the close button, scrim or system back.
 * @param selected A system colour to scroll to and outline, or null when opened normally from
 * Quick Tools or tool search.
 * @param onAddWidget Asks the launcher to add the Paint Chips widget and returns whether it
 * accepted; null hides the action, as on versions or launchers that cannot add it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialColorsToolDialog(
    onClose: () -> Unit,
    selected: SystemColor? = null,
    onAddWidget: (() -> Boolean)? = null,
) {
    ToolSheetVisit(
        toolId = ToolkitTileIds.MATERIAL_COLORS,
        source = ToolGa4Contract.ToolOpenSource.WIDGET.takeIf { selected != null },
    )

    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    ModalBottomSheet(
        modifier = Modifier
            .fillMaxHeight()
            .semantics { testTagsAsResourceId = true },
        sheetState = sheetState,
        onDismissRequest = onClose,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .testTag("material_colors_sheet"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.extraLargeCompact)
                    .padding(top = MaterialTheme.spacing.extraLargeCompact, bottom = MaterialTheme.spacing.large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TileIconBadge(
                    icon = ToolkitTileIcon.Palette,
                    accent = toolAccentOf(toolId = ToolkitTileIds.MATERIAL_COLORS),
                    size = 64.dp,
                    iconSize = 32.dp,
                )
                LargeHorizontalSpacer()
                Text(
                    text = stringResource(id = R.string.tool_material_colors_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                GeneralButton(
                    style = GeneralButtonStyle.Text,
                    onClick = onClose,
                    icon = IconSource.Vector(ToolSymbols.Close),
                    contentDescription = stringResource(id = R.string.tool_dialog_close_content_description),
                    modifier = Modifier.testTag("tool_sheet_close"),
                )
            }
            MaterialColorsToolContent(
                selected = selected,
                onAddWidget = onAddWidget,
                modifier = Modifier.weight(1f),
                contentPadding = WindowInsets.navigationBars.asPaddingValues(),
            )
        }
    }
}
