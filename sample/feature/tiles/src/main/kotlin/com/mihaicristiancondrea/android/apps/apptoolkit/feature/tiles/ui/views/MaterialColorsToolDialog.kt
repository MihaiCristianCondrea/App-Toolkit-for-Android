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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toolAccentOf
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolSheetVisit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.toHexString
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toAppColorTable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.AndroidColorData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.AndroidColorTable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ColorTable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeHorizontalSpacer
import java.util.Locale
import org.koin.compose.koinInject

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
                .testTag("material_colors_sheet")
                .padding(horizontal = MaterialTheme.spacing.large)
                .padding(top = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TileIconBadge(
                    icon = ToolkitTileIcon.Palette,
                    accent = toolAccentOf(toolId = ToolkitTileIds.MATERIAL_COLORS),
                    large = true,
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

/**
 * The Material Colors tool's body: the app's colour scheme, then Android's system palettes where
 * the version has them. Tapping a swatch copies its hex value.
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
    // The palettes follow the description, the optional widget action and the app's scheme.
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

    LazyColumn(
        state = listState,
        modifier = modifier.testTag("material_colors_list"),
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection),
            top = contentPadding.calculateTopPadding(),
            end = contentPadding.calculateEndPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding() + MaterialTheme.spacing.extraLargeCompact,
        ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        item(contentType = "description") {
            Text(
                text = stringResource(id = R.string.tool_material_colors_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                )
            }
        }
        item(contentType = "app_bento") {
            AppColorBento(table = appColorTable)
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
                )
            }
        } else {
            item(contentType = "unavailable") {
                Text(
                    text = stringResource(id = R.string.tool_material_colors_android_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Real scheme roles arranged as one connected bento, rather than nested cards. */
@Composable
private fun AppColorBento(table: ColorTable) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        Text(table.title, style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints {
            // Wider fonts use fewer columns instead of clipping role names or ARGB values.
            val fontScale = LocalDensity.current.fontScale
            val columns = when {
                fontScale > 1.6f -> 1
                maxWidth < 360.dp || fontScale > 1.2f -> 2
                else -> 3
            }
            val outer = MaterialTheme.shapes.extraLarge
            val inner = MaterialTheme.shapes.small
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                table.colors.firstOrNull()?.let { color ->
                    ColorSwatch(
                        name = color.name,
                        color = color.color,
                        hero = true,
                        shape = outer.copy(bottomStart = inner.bottomStart, bottomEnd = inner.bottomEnd),
                        modifier = Modifier.fillMaxWidth().animateVisibility(index = 0),
                    )
                }
                val rows = table.colors.drop(1).chunked(columns)
                rows.forEachIndexed { rowIndex, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                        row.forEachIndexed { columnIndex, color ->
                            val lastRow = rowIndex == rows.lastIndex
                            ColorSwatch(
                                name = color.name,
                                color = color.color,
                                shape = inner.copy(
                                    bottomEnd = if (lastRow && columnIndex == row.lastIndex) outer.bottomEnd else inner.bottomEnd,
                                    bottomStart = if (lastRow && columnIndex == 0) outer.bottomStart else inner.bottomStart,
                                ),
                                modifier = Modifier.weight(1f)
                                    .animateVisibility(index = 1 + rowIndex * columns + columnIndex),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One system palette's tones in a row; [selected], when given, is scrolled to and marked. */
@Composable
private fun AndroidToneStrip(table: AndroidColorTable, selected: SystemShade?) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        Text(table.title, style = MaterialTheme.typography.titleMedium)
        val tileWidth = 116.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val outer = MaterialTheme.shapes.extraLarge
        val inner = MaterialTheme.shapes.small
        val selectedIndex = table.colors.indexOfFirst { color -> color.shade == selected }
        val rowState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 1).coerceAtLeast(0))
        LaunchedEffect(selected, selectedIndex) {
            if (selected != null && selectedIndex >= 0) {
                rowState.scrollToItem(index = (selectedIndex - 1).coerceAtLeast(0))
            }
        }
        LazyRow(
            state = rowState,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        ) {
            items(table.colors, key = AndroidColorData::name, contentType = { "swatch" }) { color ->
                ColorSwatch(
                    name = color.name,
                    color = colorResource(color.colorResId),
                    selected = color.shade == selected,
                    shape = inner.copy(
                        topStart = if (color == table.colors.first()) outer.topStart else inner.topStart,
                        bottomStart = if (color == table.colors.first()) outer.bottomStart else inner.bottomStart,
                        topEnd = if (color == table.colors.last()) outer.topEnd else inner.topEnd,
                        bottomEnd = if (color == table.colors.last()) outer.bottomEnd else inner.bottomEnd,
                    ),
                    modifier = Modifier.width(tileWidth).animateVisibility(),
                )
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    name: String,
    color: Color,
    modifier: Modifier = Modifier,
    hero: Boolean = false,
    shape: Shape = MaterialTheme.shapes.small,
    selected: Boolean = false,
) {
    val context = LocalContext.current
    val clipboard: ClipboardRepository = koinInject()
    val hexString = color.toHexString()
    val copiedMessage = stringResource(R.string.tool_material_colors_copied, hexString)
    val visibleColor = color.compositeOver(MaterialTheme.colorScheme.surface)
    // Pick the higher-contrast ink, including for mid-tones and translucent roles.
    val contentColor = if (visibleColor.luminance() > 0.179f) Color.Black else Color.White
    Surface(
        onClick = {
            // The system confirms copies itself on Android 13+; confirm in-app only where it does not.
            val copied = try {
                clipboard.copyText(label = name, text = hexString)
                true
            } catch (_: IllegalStateException) {
                false
            }
            if (copied && !clipboard.confirmsCopies) {
                Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier.semantics { this.selected = selected },
        shape = shape,
        color = color,
        contentColor = contentColor,
        // The colour a Paint Chips chip opened, outlined in its own ink so it shows on any tone.
        border = if (selected) BorderStroke(width = 3.dp, color = contentColor) else null,
    ) {
        Column(
            modifier = Modifier.heightIn(min = if (hero) 140.dp else 104.dp).padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(name.uppercase(Locale.ENGLISH), style = MaterialTheme.typography.labelMedium)
            Text(
                hexString,
                style = if (hero) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.labelSmall,
            )
        }
    }
}

/** Android's system palettes in the tool's order, accents first, each titled in the person's language. */
@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun androidMaterialYouTables(): List<AndroidColorTable> {
    val titles: List<Pair<SystemPalette, String>> = listOf(
        SystemPalette.ACCENT1 to stringResource(id = R.string.tool_material_colors_android_accent_1),
        SystemPalette.ACCENT2 to stringResource(id = R.string.tool_material_colors_android_accent_2),
        SystemPalette.ACCENT3 to stringResource(id = R.string.tool_material_colors_android_accent_3),
        SystemPalette.NEUTRAL1 to stringResource(id = R.string.tool_material_colors_android_neutral_1),
        SystemPalette.NEUTRAL2 to stringResource(id = R.string.tool_material_colors_android_neutral_2),
    )
    return remember(titles) {
        titles.map { (palette, title) ->
            AndroidColorTable(
                palette = palette,
                title = title,
                colors = SystemShade.entries.map { shade ->
                    AndroidColorData(shade = shade, colorResId = palette.colorRes(shade = shade))
                },
            )
        }
    }
}
