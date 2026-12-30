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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.RulerConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolChoice
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/**
 * The advanced ruler's settings, in one or two [columns]: scales, measurement ranges and calibration. A
 * setting the scales on screen have no use for folds away, with the space above it.
 *
 * The scales are the calibration's reference: they follow the slider, so a real ruler held against one
 * shows when they agree.
 */
@Composable
internal fun RulerSettingsPanel(
    state: RulerToolUiState,
    landscape: Boolean,
    columns: Int,
    textWidth: Dp,
    onEvent: (RulerToolEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = state.settings
    val apart = settings.units == RulerUnits.Both && !settings.synced
    val firstUnits = if (settings.units == RulerUnits.Imperial) RulerUnits.Imperial else RulerUnits.Metric
    val parts = listOf<@Composable () -> Unit>(
        {
            RulerSetting(stringResource(R.string.tool_ruler_units)) {
                ToolChoice(
                    options = persistentListOf(
                        stringResource(R.string.tool_ruler_unit_metric),
                        stringResource(R.string.tool_ruler_unit_imperial),
                        stringResource(R.string.tool_ruler_units_both),
                    ),
                    selected = settings.units.ordinal,
                    onSelect = { onEvent(RulerToolEvent.UnitsSelected(RulerUnits.entries[it])) },
                )
            }
        },
        {
            RulerSetting(stringResource(R.string.tool_ruler_edge)) {
                ToolChoice(
                    options = persistentListOf(
                        stringResource(if (landscape) R.string.tool_ruler_top else R.string.tool_ruler_left),
                        stringResource(if (landscape) R.string.tool_ruler_bottom else R.string.tool_ruler_right),
                    ),
                    selected = settings.edge.ordinal,
                    onSelect = { onEvent(RulerToolEvent.EdgeSelected(RulerEdge.entries[it])) },
                )
            }
        },
        {
            RulerSetting(stringResource(R.string.tool_ruler_zero)) {
                ToolChoice(
                    options = persistentListOf(
                        stringResource(if (landscape) R.string.tool_ruler_left else R.string.tool_ruler_top),
                        stringResource(if (landscape) R.string.tool_ruler_right else R.string.tool_ruler_bottom),
                    ),
                    selected = if (settings.countFromEnd) 1 else 0,
                    onSelect = { onEvent(RulerToolEvent.CountFromEndChanged(it == 1)) },
                )
            }
        },
        {
            RulerSetting(stringResource(R.string.tool_ruler_inch_steps), visible = settings.units != RulerUnits.Metric) {
                ToolChoice(
                    options = RulerConstants.INCH_DIVISIONS.map { stringResource(R.string.tool_ruler_inch_step, 1, it) }.toPersistentList(),
                    selected = RulerConstants.INCH_DIVISIONS.indexOf(settings.inchDivisions),
                    onSelect = { onEvent(RulerToolEvent.InchDivisionsSelected(RulerConstants.INCH_DIVISIONS[it])) },
                )
            }
        },
        {
            val title = stringResource(if (apart) R.string.tool_ruler_range_metric else R.string.tool_ruler_range)
            RulerSetting(title) { RulerRange(title, state, firstUnits, onEvent) }
        },
        {
            val title = stringResource(R.string.tool_ruler_range_imperial)
            RulerSetting(title, visible = apart) { RulerRange(title, state, RulerUnits.Imperial, onEvent) }
        },
        { RulerCalibration(state, textWidth, onEvent) },
    )
    Column(modifier) {
        parts.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLargeIncreased)) {
                row.forEach { part -> Box(Modifier.weight(1f)) { part() } }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun RulerSetting(
    title: String,
    visible: Boolean = true,
    action: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(motion.defaultSpatialSpec(), expandFrom = Alignment.Top) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.defaultSpatialSpec(), shrinkTowards = Alignment.Top) + fadeOut(motion.defaultEffectsSpec()),
    ) {
        Column(
            modifier = Modifier.padding(top = MaterialTheme.spacing.largeIncreased),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                action()
            }
            content()
        }
    }
}

@Composable
private fun RulerRange(title: String, state: RulerToolUiState, units: RulerUnits, onEvent: (RulerToolEvent) -> Unit) {
    val lines = state.lines(units)
    val sliderState = rememberRangeSliderState(startValue = lines.start, endValue = lines.end)
    SideEffect {
        if (sliderState.startValue != lines.start) sliderState.startValue = lines.start
        if (sliderState.endValue != lines.end) sliderState.endValue = lines.end
    }
    RangeSlider(
        state = sliderState,
        onValueChange = { onEvent(RulerToolEvent.RangeChanged(units, it.start, it.endInclusive)) },
        modifier = Modifier.semantics { contentDescription = title },
    )
}

@Composable
private fun RulerCalibration(state: RulerToolUiState, textWidth: Dp, onEvent: (RulerToolEvent) -> Unit) {
    val title = stringResource(R.string.tool_ruler_calibration)
    RulerSetting(
        title = title,
        action = {
            GeneralButton(
                style = GeneralButtonStyle.Text,
                enabled = state.scale != 1f,
                onClick = { onEvent(RulerToolEvent.ResetScale) },
                label = stringResource(R.string.tool_ruler_reset),
            )
        },
    ) {
        Text(
            text = stringResource(R.string.tool_ruler_reference),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = textWidth),
        )
        val sliderState = rememberSliderState(value = state.scale, trackRange = 0.5f..2f)
        SideEffect {
            if (sliderState.value != state.scale) sliderState.value = state.scale
        }
        Slider(
            state = sliderState,
            onValueChange = { onEvent(RulerToolEvent.ScaleChanged(it)) },
            onValueChangeFinished = { onEvent(RulerToolEvent.SaveScale) },
            modifier = Modifier.semantics { contentDescription = title },
        )
        if (state.saveFailed) {
            Text(
                text = stringResource(R.string.tool_ruler_save_failed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
