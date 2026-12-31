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

import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.androidMaterialYouTables
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toAppColorTable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.AndroidColorTable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.stillWhileScrolling

/**
 * The Material Colors tool's body: the app's colour scheme, then Android's system palettes where
 * the version has them. Tapping a swatch copies its hex value.
 *
 * The palettes follow the description, the optional widget action and the app's scheme.
 *
 * @param selected A system colour to scroll to and mark, as when a Paint Chips chip opened the
 * tool; null selects nothing.
 * @param onAddWidget Asks the launcher to add the Paint Chips widget and returns whether it
 * accepted; null hides the action.
 * @param modifier Applied to the scrolling list.
 * @param contentPadding Padding inside the list, such as the navigation bar's inset; a little
 * more is added at the bottom.
 */
@Composable
internal fun MaterialColorsToolContent(
    selected: SystemColor?,
    onAddWidget: (() -> Boolean)?,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val appColorTableTitle = stringResource(id = R.string.tool_material_colors_app_scheme)
    val appColorTable = remember(colorScheme, appColorTableTitle) {
        colorScheme.toAppColorTable(title = appColorTableTitle)
    }
    val androidColorTables = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        androidMaterialYouTables()
    } else {
        emptyList()
    }
    val addWidgetFailed = stringResource(id = R.string.tool_material_colors_add_widget_failed)
    val firstPaletteIndex = if (onAddWidget != null) 3 else 2
    val selectedIndex = androidColorTables.indexOfFirst { table -> table.palette == selected?.palette }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = if (selectedIndex >= 0) firstPaletteIndex + selectedIndex else 0,
    )
    LaunchedEffect(selected, firstPaletteIndex, selectedIndex) {
        if (selected != null && selectedIndex >= 0) {
            listState.scrollToItem(index = firstPaletteIndex + selectedIndex)
        }
    }
    val layoutDirection = LocalLayoutDirection.current
    val margin = MaterialTheme.spacing.extraLargeCompact

    LazyColumn(
        state = listState,
        modifier = modifier
            .stillWhileScrolling()
            .testTag("material_colors_list"),
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection),
            top = contentPadding.calculateTopPadding(),
            end = contentPadding.calculateEndPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding() + margin,
        ),
        verticalArrangement = Arrangement.spacedBy(margin),
    ) {
        item(contentType = "description") {
            Text(
                text = stringResource(id = R.string.tool_material_colors_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = margin),
            )
        }
        if (onAddWidget != null) {
            item(contentType = "add_widget") {
                GeneralButton(
                    style = GeneralButtonStyle.Tonal,
                    onClick = {
                        if (!onAddWidget()) {
                            Toast.makeText(context, addWidgetFailed, Toast.LENGTH_SHORT).show()
                        }
                    },
                    label = stringResource(id = R.string.tool_material_colors_add_widget),
                    icon = IconSource.Vector(ToolSymbols.Widgets),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = margin),
                )
            }
        }
        item(contentType = "app_bento") {
            AppColorBento(table = appColorTable, modifier = Modifier.padding(horizontal = margin))
        }
        if (androidColorTables.isNotEmpty()) {
            items(
                items = androidColorTables,
                key = AndroidColorTable::title,
                contentType = { "tone_strip" },
            ) { table ->
                AndroidToneStrip(
                    table = table,
                    selected = selected?.shade?.takeIf { selected.palette == table.palette },
                    margin = margin,
                )
            }
        } else {
            item(contentType = "unavailable") {
                Text(
                    text = stringResource(id = R.string.tool_material_colors_android_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = margin),
                )
            }
        }
    }
}
