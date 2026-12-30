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

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonIconPosition
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.CommonDropdownMenuItem
import kotlinx.collections.immutable.ImmutableList

/**
 * The value picker of one control: a button showing the current option, and the menu of all of them.
 *
 * [controlLabel] only names the control for screen readers, which would otherwise hear the value
 * without knowing what it sets.
 */
@Composable
internal fun <T> AnimationOptionMenu(
    controlLabel: String,
    selected: T,
    options: ImmutableList<T>,
    optionLabel: @Composable (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded: Boolean by rememberSaveable { mutableStateOf(value = false) }
    val selectedLabel: String = optionLabel(selected)

    Box(modifier = modifier) {
        GeneralButton(
            onClick = { expanded = true },
            style = GeneralButtonStyle.Tonal,
            label = selectedLabel,
            icon = IconSource.Vector(imageVector = Icons.Rounded.ArrowDropDown),
            iconPosition = ButtonIconPosition.End,
            contentDescription = "$controlLabel: $selectedLabel",
        )
        DropdownMenu(
            expanded = expanded,
            shape = MaterialTheme.shapes.largeIncreased,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                CommonDropdownMenuItem(
                    text = optionLabel(option),
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
