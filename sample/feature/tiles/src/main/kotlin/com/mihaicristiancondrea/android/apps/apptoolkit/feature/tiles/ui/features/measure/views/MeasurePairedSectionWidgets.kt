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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.trackToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.states.BillSplitterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.styles.MeasureWidgetDetailStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.formatBillAmount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.labelResId
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolPair
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun MeasurePairedSectionWidgets(
    visibleTools: List<ToolkitTile>,
    bill: BillSplitterToolUiState,
    converter: UnitConverterToolUiState,
    protractorAngle: Float,
    locale: Locale,
    onOpenTool: (String) -> Unit,
) {
    ToolPair(tools = visibleTools) { tile, shape ->
        val colors = ToolCardDefaults.colors(accent = tile.accent)
        MeasureWidget(
            tile = tile,
            onOpen = { onOpenTool(tile.id) },
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxHeight()
                .trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id),
            shape = shape,
            colors = colors,
        ) {
            when (tile.id) {
                ToolkitTileIds.RULER -> {
                    MeasureFace(protractor = false, color = colors.accent)
                    MeasureDetail(
                        value = "mm / in",
                        note = stringResource(id = R.string.widget_ruler_note),
                        colors = colors,
                    )
                }

                ToolkitTileIds.PROTRACTOR -> {
                    MeasureFace(protractor = true, color = colors.accent, angle = protractorAngle)
                    MeasureDetail(
                        value = stringResource(
                            id = R.string.tile_service_azimuth_format,
                            protractorAngle.roundToInt(),
                        ),
                        note = stringResource(id = R.string.widget_protractor_note),
                        colors = colors,
                    )
                }

                ToolkitTileIds.UNIT_CONVERTER -> {
                    Column(
                        modifier = Modifier.weight(weight = 1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(
                            space = MaterialTheme.spacing.extraSmallIncreased,
                        ),
                    ) {
                        ConversionLine(value = converter.left, unit = converter.from.symbol)
                        Icon(
                            imageVector = ToolSymbols.SwapVert,
                            contentDescription = null,
                            modifier = Modifier.size(size = 20.dp),
                        )
                        ConversionLine(value = converter.right, unit = converter.to.symbol)
                    }
                    Text(
                        text = stringResource(id = converter.category.labelResId()),
                        style = MeasureWidgetDetailStyle,
                    )
                }

                ToolkitTileIds.BILL_SPLITTER -> {
                    Icon(
                        imageVector = ToolSymbols.Rounded.Group,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(bottom = MaterialTheme.spacing.extraSmall)
                            .size(size = 40.dp),
                    )
                    Text(
                        text = bill.result?.let {
                            formatBillAmount(
                                amount = it.perPerson,
                                currency = bill.currency,
                                locale = locale,
                            )
                        } ?: "—",
                        style = MaterialTheme.typography.headlineLarge.copy(lineHeight = 38.sp),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(id = R.string.tool_bill_per_person).lowercase(locale),
                        style = MeasureWidgetDetailStyle,
                    )
                    val tipSummary = if (bill.tipEnabled) {
                        stringResource(id = R.string.tool_tip_percent, bill.tipPercent) +
                            " " +
                            stringResource(id = R.string.tool_bill_tip).lowercase(locale)
                    } else {
                        stringResource(id = R.string.no_tip)
                    }
                    val peopleCount = bill.people.toIntOrNull() ?: 1
                    val peopleSummary = pluralStringResource(
                        id = R.plurals.widget_people,
                        count = peopleCount,
                        peopleCount,
                    )
                    Text(
                        text = "$tipSummary · $peopleSummary",
                        style = MeasureWidgetDetailStyle,
                    )
                }
            }
        }
    }
}
