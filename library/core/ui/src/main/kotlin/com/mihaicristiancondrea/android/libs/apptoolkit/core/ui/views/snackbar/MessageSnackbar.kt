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


package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.IconFromSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.CustomSnackbarVisuals
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.MessageSnackbarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.snackbar.MessageSnackbarDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle

/**
 * Renders [data] as a Material snackbar with optional icon, action, and dismiss button.
 *
 * [CustomSnackbarVisuals] can set the style and colors. Plain Material visuals use
 * [MessageSnackbarStyle.Normal].
 */
@Composable
fun MessageSnackbar(data: SnackbarData, modifier: Modifier = Modifier) {
    val visuals = data.visuals
    val custom = visuals as? CustomSnackbarVisuals
    val colors = custom?.colors ?: MessageSnackbarDefaults.colors(custom?.style ?: MessageSnackbarStyle.Normal)
    val actionLabel = visuals.actionLabel
    Snackbar(
        modifier = modifier.padding(all = MaterialTheme.spacing.large),
        containerColor = colors.containerColor,
        contentColor = colors.contentColor,
        action = actionLabel?.let { label ->
            {
                GeneralButton(
                    style = GeneralButtonStyle.Text,
                    onClick = data::performAction,
                    label = label,
                    contentColor = colors.actionColor,
                )
            }
        },
        dismissAction = if (visuals.withDismissAction) {
            {
                GeneralButton(
                    style = GeneralButtonStyle.Text,
                    onClick = data::dismiss,
                    icon = IconSource.Vector(Icons.Outlined.Close),
                    contentDescription = stringResource(android.R.string.cancel),
                    contentColor = colors.contentColor,
                )
            }
        } else {
            null
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            custom?.icon?.let { icon ->
                IconFromSource(
                    icon = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = MaterialTheme.spacing.medium)
                        .size(size = MaterialTheme.size.small),
                    tint = colors.contentColor,
                )
            }
            Text(text = visuals.message)
        }
    }
}
