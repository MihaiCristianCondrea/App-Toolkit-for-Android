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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.logGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics.SETTINGS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics.SettingsActionNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics.settingsActionGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.contracts.SettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.search.rememberSettingsSearchIndex
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.states.SettingsUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.views.SettingsList
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.ShellBackHandler
import org.koin.compose.viewmodel.koinViewModel

/**
 * Host-supplied settings categories with search and navigation. A row's external action gets
 * first chance to handle a click; otherwise its destination opens, beside the list on wide
 * windows or over it on phones.
 *
 * Owns [SettingsViewModel], tracking, and a saved search query. Loading on each composition
 * entry refreshes row summaries. The query remains with the list while a result opens beside
 * it; Back clears it before leaving the page.
 */
@Composable
fun SettingsScreen() {
    val viewModel: SettingsViewModel = koinViewModel()
    val state: SettingsUiState by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalShellNavigator.current
    val telemetry = LocalTelemetry.current

    LaunchedEffect(key1 = Unit) {
        viewModel.onEvent(event = SettingsEvent.Load)
    }

    var query by rememberSaveable { mutableStateOf(value = "") }
    val config: SettingsConfig? = (state.config as? Loadable.Ready)?.value
    val results: List<SettingsPreference>? = config?.let { loaded ->
        val index = rememberSettingsSearchIndex(config = loaded)
        remember(key1 = index, key2 = query) {
            if (query.isBlank()) null else index.matching(query = query)
        }
    }
    ShellBackHandler(enabled = config != null && query.isNotEmpty()) { query = "" }

    ScreenHost(screen = SETTINGS_SCREEN, status = state.config) {
        SettingsScreenContent(
            state = state,
            contentPadding = contentPadding(),
            query = query,
            onQueryChange = { query = it },
            results = results,
            onPreferenceClick = { preference ->
                if (preference.action?.invoke() != true) {
                    preference.destination?.let { destination ->
                        navigator.navigate(key = destination)
                    }
                }
            },
            onRetry = {
                telemetry.logGa4Event(
                    ga4Event = settingsActionGa4Event(actionName = SettingsActionNames.RETRY_LOAD),
                )
                viewModel.onEvent(event = SettingsEvent.Load)
            },
        )
    }
}

/**
 * The stateless half of [SettingsScreen]: the list, or its loading, empty or failure state.
 *
 * The empty and failure states keep the settings icon and always offer a retry, which
 * [SettingsScreen] logs before it reloads.
 *
 * @param query The search query; [onQueryChange] edits it.
 * @param results The rows the search found, or null while there is no query.
 * @param onPreferenceClick A row was tapped.
 * @param onRetry The empty or failure state's retry was tapped.
 */
@Composable
internal fun SettingsScreenContent(
    state: SettingsUiState,
    contentPadding: PaddingValues,
    query: String,
    onQueryChange: (String) -> Unit,
    results: List<SettingsPreference>?,
    onPreferenceClick: (SettingsPreference) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenStateHandler(
        state = state.config,
        modifier = modifier,
        contentPadding = contentPadding,
        onRetry = onRetry,
        retryWhenEmpty = true,
        icon = Icons.Outlined.Settings,
        onSuccess = { ready ->
            SettingsList(
                paddingValues = contentPadding,
                settingsConfig = ready.value,
                onPreferenceClick = onPreferenceClick,
                query = query,
                onQueryChange = onQueryChange,
                results = results,
            )
        },
    )
}
