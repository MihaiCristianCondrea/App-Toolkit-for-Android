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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchPreset
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton

@Composable
internal fun PresetControls(
    currentLevel: Int,
    maximumLevel: Int,
    onPresetSelected: (TorchPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val halfLevel = ((maximumLevel + 1) / 2).coerceAtLeast(1)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        PresetButton(
            label = stringResource(R.string.flash_dimmer_maximum),
            selected = currentLevel == maximumLevel,
            onClick = { onPresetSelected(TorchPreset.Maximum) },
            modifier = Modifier.weight(1f),
        )
        PresetButton(
            label = stringResource(R.string.flash_dimmer_half),
            selected = currentLevel == halfLevel,
            onClick = { onPresetSelected(TorchPreset.Half) },
            modifier = Modifier.weight(1f),
        )
        PresetButton(
            label = stringResource(R.string.flash_dimmer_minimum),
            selected = currentLevel == 1,
            onClick = { onPresetSelected(TorchPreset.Minimum) },
            modifier = Modifier.weight(1f),
        )
        PresetButton(
            label = stringResource(R.string.flash_dimmer_turn_off),
            selected = currentLevel == 0,
            onClick = { onPresetSelected(TorchPreset.Off) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PresetButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (selected) {
        GeneralButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            measurements = ButtonMeasurements.Medium,
            label = label,
        )
    } else {
        GeneralButton(
            style = GeneralButtonStyle.Tonal,
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            measurements = ButtonMeasurements.Medium,
            label = label,
        )
    }
}
