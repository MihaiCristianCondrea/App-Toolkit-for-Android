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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dialogs

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton

/**
 * Material's clock, opened at [minuteOfDay]. A window too low for the dial gets the two number fields.
 * The caller owns visibility. Cancel calls [onDismiss]; confirm calls [onDismiss] before
 * [onTimeSelected].
 *
 * @param onTimeSelected Receives the chosen time, in minutes after midnight.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(minuteOfDay: Int, onTimeSelected: (minuteOfDay: Int) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(initialHour = minuteOfDay / 60, initialMinute = minuteOfDay % 60)
    val fitsDial = LocalWindowInfo.current.containerDpSize.height >= TimePickerDialogDefaults.MinHeightForTimePicker

    TimePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GeneralButton(
                onClick = {
                    onDismiss()
                    onTimeSelected(state.hour * 60 + state.minute)
                },
                label = stringResource(id = android.R.string.ok),
            )
        },
        title = {
            TimePickerDialogDefaults.Title(displayMode = if (fitsDial) TimePickerDisplayMode.Picker else TimePickerDisplayMode.Input)
        },
        dismissButton = {
            GeneralButton(
                style = GeneralButtonStyle.Outlined,
                onClick = onDismiss,
                label = stringResource(id = android.R.string.cancel),
            )
        },
    ) {
        if (fitsDial) TimePicker(state = state) else TimeInput(state = state)
    }
}
