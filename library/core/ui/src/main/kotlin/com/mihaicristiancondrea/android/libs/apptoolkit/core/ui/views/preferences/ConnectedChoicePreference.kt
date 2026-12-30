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

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ConnectedChoiceGroup
import kotlinx.collections.immutable.ImmutableList

/**
 * A setting with a few short values: its name and a connected group of buttons that shows them all, so
 * one tap picks another. For more or longer values use [ChoicePreferenceItem], which lists them in a
 * dialog.
 *
 * @param optionLabel What a button shows.
 * @param optionDescription What a screen reader says for it.
 */
@Composable
fun <T> ConnectedChoicePreference(
    title: String,
    options: ImmutableList<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    optionDescription: @Composable (T) -> String = optionLabel,
    shapes: ListItemShapes = PreferenceItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = PreferenceItemDefaults.colors(),
) {
    PreferenceSurface(modifier = modifier, shapes = shapes, colors = colors) {
        PreferenceCopy(title = title, summary = summary)
        ConnectedChoiceGroup(
            options = options,
            selected = selected,
            onSelect = onSelect,
            modifier = Modifier.padding(top = MaterialTheme.spacing.large),
            optionModifier = { option ->
                val description = optionDescription(option)
                Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = description }
            },
        ) { option ->
            Text(text = optionLabel(option), textAlign = TextAlign.Center)
        }
    }
}
