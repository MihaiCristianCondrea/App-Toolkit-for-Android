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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.views

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ConversionCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.contracts.UnitConverterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.labelResId
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick

/** A selected chip trades its icon for a check mark, as the kit's filter chips do. */
@Composable
fun UnitConverterTool(state: UnitConverterToolUiState, onEvent: (UnitConverterToolEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            items(ConversionCategory.entries.size) { index ->
                val category = ConversionCategory.entries[index]
                FilterChip(
                    selected = state.category == category,
                    onClick = { onEvent(UnitConverterToolEvent.CategorySelected(category)) },
                    label = { Text(stringResource(category.labelResId())) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (category == state.category) ToolSymbols.Check else when (category) {
                                ConversionCategory.Length -> ToolSymbols.Rounded.Straighten
                                ConversionCategory.Mass -> ToolSymbols.Rounded.Weight
                                ConversionCategory.Temperature -> ToolSymbols.Rounded.Thermostat
                                ConversionCategory.Volume -> ToolSymbols.Rounded.WaterDrop
                                ConversionCategory.Data -> ToolSymbols.Rounded.Storage
                            },
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    },
                )
            }
        }
        Box {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                ConversionInput(state.left, state.from, R.string.tool_converter_from, state.invalidInput && state.editingLeft,
                    onInput = { onEvent(UnitConverterToolEvent.InputChanged(it, left = true)) },
                    onUnit = { onEvent(UnitConverterToolEvent.UnitSelected(it, left = true)) })
                ConversionInput(state.right, state.to, R.string.tool_converter_to, state.invalidInput && !state.editingLeft,
                    onInput = { onEvent(UnitConverterToolEvent.InputChanged(it, left = false)) },
                    onUnit = { onEvent(UnitConverterToolEvent.UnitSelected(it, left = false)) })
            }
            FilledTonalIconButton(onClick = { onEvent(UnitConverterToolEvent.Swap) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = MaterialTheme.spacing.largeIncreased)
                    .size(size = MaterialTheme.size.extraExtraLarge).bounceClick().border(4.dp, MaterialTheme.colorScheme.surface, CircleShape).padding(MaterialTheme.spacing.extraSmall)) {
                Icon(ToolSymbols.SwapVert, stringResource(R.string.swap_units))
            }
        }
        if (state.invalidInput) {
            Text(stringResource(R.string.tool_converter_invalid), color = MaterialTheme.colorScheme.error)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                Icon(ToolSymbols.Edit, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.tool_converter_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (state.category == ConversionCategory.Data) Text(stringResource(R.string.tool_converter_decimal_note))
    }
}
