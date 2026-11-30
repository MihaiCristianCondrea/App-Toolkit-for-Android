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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.contracts.ThemeSettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.mappers.iconImageVector
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.states.ThemeSettingsUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.views.dialogs.WeatherEffectDialog
import org.koin.compose.viewmodel.koinViewModel

/**
 * The theme page's app bar action, once the About screen's easter egg is found: a button showing
 * the weather effect in use, which opens a dialog to choose another.
 *
 * It shares the page's [ThemeSettingsViewModel], so it appears once the page has loaded and
 * disappears for anyone who has not found the easter egg. A failed save shows through the page's
 * messages.
 */
@Composable
internal fun WeatherEffectAction() {
    val viewModel: ThemeSettingsViewModel = koinViewModel()
    val state: ThemeSettingsUiState by viewModel.state.collectAsStateWithLifecycle()
    if (!state.seasonalThemesUnlocked) return
    var open by rememberSaveable { mutableStateOf(false) }

    AnimatedIconButtonDirection(
        fromRight = true,
        icon = ToolkitIcon.Vector(state.weatherEffect.iconImageVector()),
        contentDescription = stringResource(R.string.weather_effect),
        onClick = { open = true },
    )

    if (open) {
        WeatherEffectDialog(
            current = state.weatherEffect,
            onDismiss = { open = false },
            onSelected = { viewModel.onEvent(ThemeSettingsEvent.SetWeatherEffect(it)) },
        )
    }
}
