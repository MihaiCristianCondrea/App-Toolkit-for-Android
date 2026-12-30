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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.RulerConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/**
 * The advanced ruler's settings: scales, measurement range and calibration.
 *
 * The scales are the reference: they follow the slider, so a real ruler held against one shows when
 * they agree.
 */
@Composable
internal fun RulerSettingsPanel(
    state: RulerToolUiState,
    landscape: Boolean,
    onEvent: (RulerToolEvent) -> Unit,
) {
    val settings = state.settings
    val rangeLabel = stringResource(R.string.tool_ruler_range)
    val calibrationLabel = stringResource(R.string.tool_ruler_calibration)
    val first = stringResource(if (landscape) R.string.tool_ruler_top else R.string.tool_ruler_left)
    val second = stringResource(if (landscape) R.string.tool_ruler_bottom else R.string.tool_ruler_right)
    val zeroFirst = stringResource(if (landscape) R.string.tool_ruler_left else R.string.tool_ruler_top)
    val zeroSecond = stringResource(if (landscape) R.string.tool_ruler_right else R.string.tool_ruler_bottom)

    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        RulerSetting(stringResource(R.string.tool_ruler_units)) {
            RulerChoice(
                options = persistentListOf(
                    stringResource(R.string.tool_ruler_units_metric),
                    stringResource(R.string.tool_ruler_units_imperial),
                    stringResource(R.string.tool_ruler_units_both),
                ),
                selected = settings.units.ordinal,
                onSelect = { onEvent(RulerToolEvent.UnitsSelected(RulerUnits.entries[it])) },
            )
        }
        RulerSetting(stringResource(R.string.tool_ruler_edge)) {
            RulerChoice(
                options = persistentListOf(first, second),
                selected = settings.edge.ordinal,
                onSelect = { onEvent(RulerToolEvent.EdgeSelected(RulerEdge.entries[it])) },
            )
        }
        RulerSetting(stringResource(R.string.tool_ruler_zero)) {
            RulerChoice(
                options = persistentListOf(zeroFirst, zeroSecond),
                selected = if (settings.countFromEnd) 1 else 0,
                onSelect = { onEvent(RulerToolEvent.CountFromEndChanged(it == 1)) },
            )
        }
        if (settings.units != RulerUnits.Metric) {
            RulerSetting(stringResource(R.string.tool_ruler_inch_steps)) {
                RulerChoice(
                    options = RulerConstants.INCH_DIVISIONS.map { stringResource(R.string.tool_ruler_inch_step, it) }.toPersistentList(),
                    selected = RulerConstants.INCH_DIVISIONS.indexOf(settings.inchDivisions),
                    onSelect = { onEvent(RulerToolEvent.InchDivisionsSelected(RulerConstants.INCH_DIVISIONS[it])) },
                )
            }
        }

        RulerSetting(rangeLabel) {
            val rangeSliderState = rememberRangeSliderState(startValue = state.start, endValue = state.end)
            androidx.compose.runtime.SideEffect {
                if (rangeSliderState.startValue != state.start) rangeSliderState.startValue = state.start
                if (rangeSliderState.endValue != state.end) rangeSliderState.endValue = state.end
            }
            RangeSlider(
                state = rangeSliderState,
                onValueChange = { onEvent(RulerToolEvent.RangeChanged(it.start, it.endInclusive)) },
                modifier = Modifier.semantics { contentDescription = rangeLabel },
            )
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(MaterialTheme.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(calibrationLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    GeneralButton(
                        style = GeneralButtonStyle.Text,
                        enabled = state.scale != 1f,
                        onClick = { onEvent(RulerToolEvent.ResetScale) },
                        label = stringResource(R.string.tool_ruler_reset),
                    )
                }
                Text(text = stringResource(R.string.tool_ruler_reference), style = MaterialTheme.typography.bodySmall)
                val scaleSliderState = rememberSliderState(value = state.scale, trackRange = 0.5f..2f)
                androidx.compose.runtime.SideEffect {
                    if (scaleSliderState.value != state.scale) scaleSliderState.value = state.scale
                }
                Slider(
                    state = scaleSliderState,
                    onValueChange = { onEvent(RulerToolEvent.ScaleChanged(it)) },
                    onValueChangeFinished = { onEvent(RulerToolEvent.SaveScale) },
                    modifier = Modifier.semantics { contentDescription = calibrationLabel },
                )
                if (state.saveFailed) {
                    Text(text = stringResource(R.string.tool_ruler_save_failed), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun RulerSetting(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        content()
    }
}
