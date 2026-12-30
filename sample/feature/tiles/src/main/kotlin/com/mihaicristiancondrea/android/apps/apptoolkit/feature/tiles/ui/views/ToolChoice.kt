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

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ConnectedChoiceGroup
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * A connected choice between two to four short [options], whose names shrink rather than wrap, so they
 * fit a narrow place, such as the one between two scales of the ruler.
 *
 * @param primary Whether the picked option takes the strongest colour, as the ruler's mode does.
 */
@Composable
internal fun ToolChoice(options: ImmutableList<String>, selected: Int, onSelect: (Int) -> Unit, primary: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    ConnectedChoiceGroup(
        options = options.indices.toImmutableList(),
        selected = selected,
        onSelect = { if (it != selected) onSelect(it) },
        colors = ToggleButtonDefaults.colors(
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurfaceVariant,
            checkedContainerColor = if (primary) colors.primary else colors.primaryContainer,
            checkedContentColor = if (primary) colors.onPrimary else colors.onPrimaryContainer,
        ),
    ) { index ->
        Text(
            text = options[index],
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = MaterialTheme.typography.labelLarge.fontSize),
        )
    }
}
