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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import kotlin.math.roundToInt

/**
 * A setting with many values: its name, what it means now, in words, and a slider. The words follow
 * the thumb, and [onValueChange] is called once, when the thumb is let go.
 *
 * @param valueText What a value means.
 * @param endText How the first and last value of [range] are written under the slider.
 */
@Composable
fun SliderPreference(
    title: String,
    value: Int,
    range: IntRange,
    valueText: @Composable (Int) -> String,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
    endText: @Composable (Int) -> String = valueText,
    shapes: ListItemShapes = PreferenceItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = PreferenceItemDefaults.colors(),
) {
    val slider = rememberSliderState(
        value = value.toFloat(),
        steps = (range.last - range.first) / step - 1,
        trackRange = range.first.toFloat()..range.last.toFloat(),
    )
    LaunchedEffect(value) { slider.value = value.toFloat() }
    val text = valueText(slider.value.roundToInt())

    PreferenceSurface(modifier = modifier, shapes = shapes, colors = colors) {
        PreferenceCopy(title = title, modifier = Modifier.padding(bottom = MaterialTheme.spacing.medium))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clearAndSetSemantics {},
        )
        Slider(
            state = slider,
            onValueChange = { slider.value = it },
            onValueChangeFinished = { onValueChange(slider.value.roundToInt()) },
            colors = SliderDefaults.colors(activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent),
            modifier = Modifier.semantics {
                contentDescription = title
                stateDescription = text
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf(range.first, range.last).forEach { end ->
                Text(
                    text = endText(end),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
