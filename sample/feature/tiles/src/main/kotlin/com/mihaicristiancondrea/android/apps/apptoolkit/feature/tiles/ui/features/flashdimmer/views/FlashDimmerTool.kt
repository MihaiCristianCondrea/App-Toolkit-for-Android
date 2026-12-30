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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchPreset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ResultPill
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

@Composable
fun FlashDimmerTool(
    state: TorchState,
    onLevelChanged: (Int) -> Unit,
    onPresetSelected: (TorchPreset) -> Unit,
) {
    val capabilities = state.capabilities

    if (!capabilities.isAvailable) {
        ResultPill(
            label = stringResource(R.string.flash_dimmer_unavailable),
            modifier = Modifier.fillMaxWidth(),
        )
        return
    }

    if (!capabilities.supportsDimming) {
        SimpleTorchControl(state = state, onPresetSelected = onPresetSelected)
        return
    }

    val maximumLevel = capabilities.maximumLevel
    val levelDescription = stringResource(
        R.string.flash_dimmer_level,
        state.currentLevel,
        maximumLevel,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        Text(
            text = levelDescription,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PresetControls(
                currentLevel = state.currentLevel,
                maximumLevel = maximumLevel,
                onPresetSelected = onPresetSelected,
                modifier = Modifier
                    .weight(3f)
                    .fillMaxHeight(),
            )
            SegmentedLevelControl(
                currentLevel = state.currentLevel,
                maximumLevel = maximumLevel,
                stateDescription = levelDescription,
                onLevelChanged = onLevelChanged,
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
                    .padding(horizontal = MaterialTheme.spacing.medium),
            )
        }
    }
}
