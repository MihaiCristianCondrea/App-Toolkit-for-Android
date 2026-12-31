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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseSection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters.formatPercent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.ConnectedChoicePreference
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.DayPicker
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.SliderPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.TimePreference
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.SmallVerticalSpacer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek

/** The preference rows that hold a value: a slider, a few connected choices, days and a time. */
@Composable
fun ValuePreferenceShowcase() {
    var percent by rememberSaveable { mutableIntStateOf(80) }
    var size by rememberSaveable { mutableIntStateOf(R.string.components_button_size_medium) }
    var days by rememberSaveable { mutableStateOf(listOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)) }
    var minuteOfDay by rememberSaveable { mutableIntStateOf(19 * 60) }
    val colors = PreferenceItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)

    ShowcaseSection {
        Text(
            text = stringResource(id = R.string.components_preference_group_values),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = MaterialTheme.spacing.small),
        )
        SmallVerticalSpacer()
        SliderPreference(
            title = stringResource(id = R.string.components_slider_title),
            value = percent,
            range = 50..95,
            step = 5,
            valueText = { formatPercent(percent = it) },
            onValueChange = { percent = it },
            shapes = PreferenceItemDefaults.segmentedShapes(index = 0, count = 4),
            colors = colors,
        )
        ConnectedChoicePreference(
            title = stringResource(id = R.string.components_connected_choice_title),
            options = persistentListOf(
                R.string.components_button_size_small,
                R.string.components_button_size_medium,
                R.string.components_button_size_large,
            ),
            selected = size,
            optionLabel = { stringResource(id = it) },
            onSelect = { size = it },
            shapes = PreferenceItemDefaults.segmentedShapes(index = 1, count = 4),
            colors = colors,
        )
        DayPicker(
            title = stringResource(id = R.string.components_days_title),
            selected = days.toImmutableSet(),
            onToggle = { day -> days = if (day in days) days - day else days + day },
            shapes = PreferenceItemDefaults.segmentedShapes(index = 2, count = 4),
            colors = colors,
        )
        TimePreference(
            title = stringResource(id = R.string.components_time_title),
            minuteOfDay = minuteOfDay,
            onTimeSelected = { minuteOfDay = it },
            shapes = PreferenceItemDefaults.segmentedShapes(index = 3, count = 4),
            colors = colors,
        )
    }
}
