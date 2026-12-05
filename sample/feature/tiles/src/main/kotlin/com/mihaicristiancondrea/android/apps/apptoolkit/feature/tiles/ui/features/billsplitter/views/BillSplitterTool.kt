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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.views

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BillCurrency
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.formatBillAmount
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.contracts.BillSplitterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.states.BillSplitterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.parsers.parseToolLongOrNull
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import java.text.NumberFormat

@Composable
fun BillSplitterTool(state: BillSplitterToolUiState, onEvent: (BillSplitterToolEvent) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val money: (java.math.BigDecimal) -> String = { formatBillAmount(it, state.currency, locale) }
    var currenciesOpen by remember { mutableStateOf(false) }
    val people = parseToolLongOrNull(input = state.people)
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = state.bill, onValueChange = { onEvent(BillSplitterToolEvent.BillChanged(it)) },
                label = { Text(stringResource(R.string.tool_bill_amount)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, isError = state.invalidInput, modifier = Modifier.weight(1f))
            androidx.compose.foundation.layout.Box {
                androidx.compose.material3.OutlinedButton(onClick = { currenciesOpen = true }) { Text(state.currency.code) }
                DropdownMenu(expanded = currenciesOpen, onDismissRequest = { currenciesOpen = false }) {
                    BillCurrency.entries.forEach { currency ->
                        DropdownMenuItem(text = { Text(currency.code) }, onClick = { currenciesOpen = false; onEvent(BillSplitterToolEvent.CurrencySelected(currency)) })
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().toggleable(value = state.tipEnabled, role = Role.Checkbox,
            onValueChange = { onEvent(BillSplitterToolEvent.TipEnabled(it)) }), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.tipEnabled, onCheckedChange = null)
            Text(stringResource(R.string.tool_bill_tip))
        }
        AnimatedVisibility(visible = state.tipEnabled) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(10, 15, 20).forEachIndexed { index, percent ->
                SegmentedButton(
                    selected = state.tipPercent == percent,
                    onClick = { onEvent(BillSplitterToolEvent.TipSelected(percent)) },
                    shape = SegmentedButtonDefaults.itemShape(index, 3),
                ) {
                    Text(stringResource(R.string.tool_tip_percent, percent))
                }
            }
        }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { onEvent(BillSplitterToolEvent.RemovePerson) },
                enabled = people != null && people > 1,
            ) {
                Icon(ToolSymbols.Remove, stringResource(R.string.tool_bill_remove_person))
            }
            OutlinedTextField(
                value = state.people,
                onValueChange = { onEvent(BillSplitterToolEvent.PeopleChanged(it)) },
                label = { Text(stringResource(R.string.tool_bill_people)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = state.invalidInput,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { onEvent(BillSplitterToolEvent.AddPerson) },
                enabled = people != null && people in 1 until Long.MAX_VALUE,
            ) {
                Icon(ToolSymbols.Add, stringResource(R.string.tool_bill_add_person))
            }
        }
        if (state.invalidInput) {
            Text(stringResource(R.string.tool_converter_invalid), color = MaterialTheme.colorScheme.error)
        }
        state.result?.let { result ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(MaterialTheme.spacing.large),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                ) {
                    Text(stringResource(R.string.tool_bill_per_person), style = MaterialTheme.typography.labelLarge)
                    Text(money(result.perPerson), style = MaterialTheme.typography.displayMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
                        BillSummary(stringResource(R.string.tool_bill_total), money(result.total), Modifier.weight(1f))
                        BillSummary(stringResource(R.string.tool_bill_tip), money(result.tip), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                        Icon(ToolSymbols.Info, contentDescription = null)
                        Text(stringResource(R.string.bill_rounding, state.currency.digits), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun BillSummary(label: String, amount: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraTiny)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(amount, style = MaterialTheme.typography.bodyLarge)
    }
}
