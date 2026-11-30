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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.views.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.WeatherEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.style.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dialogs.BasicAlertDialog
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.InfoMessageSection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.RadioButtonPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.mappers.iconImageVector
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.mappers.labelResId
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * Chooses what falls over the app, the way the display settings choose the startup page: radio
 * rows, applied with Done.
 */
@Composable
internal fun WeatherEffectDialog(
    current: WeatherEffect,
    onDismiss: () -> Unit,
    onSelected: (WeatherEffect) -> Unit,
) {
    var selected by rememberSaveable(current) { mutableStateOf(current) }
    val options = WeatherEffect.entries

    BasicAlertDialog(
        onDismiss = onDismiss,
        onConfirm = {
            if (selected != current) {
                onSelected(selected)
            }
            onDismiss()
        },
        icon = selected.iconImageVector(),
        showDismissButton = false,
        confirmButtonText = stringResource(id = CoreUiR.string.done_button_content_description),
        title = stringResource(id = R.string.weather_effect),
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap)) {
                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
                ) {
                    options.forEachIndexed { index, effect ->
                        RadioButtonPreferenceItem(
                            text = stringResource(id = effect.labelResId()),
                            selected = selected == effect,
                            shapes = PreferenceItemDefaults.segmentedShapes(
                                index = index,
                                count = options.size,
                            ),
                            onSelect = { selected = effect },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(height = MaterialTheme.spacing.medium))
                InfoMessageSection(message = stringResource(id = R.string.weather_effect_info))
            }
        },
    )
}
