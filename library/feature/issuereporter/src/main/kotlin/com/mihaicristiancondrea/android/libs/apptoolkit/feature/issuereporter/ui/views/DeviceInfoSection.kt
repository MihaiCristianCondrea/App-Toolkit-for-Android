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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.models.DeviceInfoUiModel

/**
 * What will be attached to the report, as two grouped components: a header and its content.
 * Expansion is saved per instance with [rememberSaveable].
 *
 * @param onExpandedChange Called with the new expansion after each toggle, so the caller can load
 * the details the first time and report the toggle.
 */
@Composable
internal fun DeviceInfoSection(
    deviceInfo: Loadable<DeviceInfoUiModel>,
    onExpandedChange: (expanded: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded: Boolean by rememberSaveable { mutableStateOf(value = false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
    ) {
        DeviceInfoHeaderCard(
            expanded = expanded,
            onToggle = {
                expanded = !expanded
                onExpandedChange(expanded)
            },
        )

        DeviceInfoContentCard(expanded = expanded, deviceInfo = deviceInfo)
    }
}
