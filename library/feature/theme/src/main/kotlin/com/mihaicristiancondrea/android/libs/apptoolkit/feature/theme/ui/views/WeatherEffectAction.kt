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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.views

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.WeatherEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.mappers.iconImageVector
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.views.dialogs.WeatherEffectDialog

/** Shows the active weather effect and lets the user choose a different one. */
@Composable
internal fun WeatherEffectAction(
    effect: WeatherEffect,
    onEffectSelected: (WeatherEffect) -> Unit,
    style: GeneralButtonStyle = GeneralButtonStyle.Text,
) {
    var open by rememberSaveable { mutableStateOf(value = false) }

    AnimatedIconButtonDirection(
        fromRight = true,
        icon = ToolkitIcon.Vector(imageVector = effect.iconImageVector()),
        contentDescription = stringResource(id = R.string.weather_effect),
        style = style,
        containerColor = if (style == GeneralButtonStyle.Tonal) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            null
        },
        onClick = { open = true },
    )

    if (open) {
        WeatherEffectDialog(
            current = effect,
            onDismiss = { open = false },
            onSelected = onEffectSelected,
        )
    }
}
