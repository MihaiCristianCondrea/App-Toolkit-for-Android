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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.logGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics.SETTINGS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics.SettingsActionNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics.settingsActionGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.contracts.SettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.mappers.toSettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchEnvironment
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.mappers.toSettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreferenceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.states.SettingsUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.views.SettingsList
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.ShellBackHandler
import org.koin.compose.viewmodel.koinViewModel

/**
 * The host's root settings with search and navigation. A row's action gets first chance to
 * handle a click; otherwise its destination opens, beside the list on wide windows or over it on
 * phones.
 *
 * The rows come from the host's `SettingsLocalDataSource`; this screen adds what only the UI
 * knows. An app passes its own styles and action handler by registering the screen itself:
 *
 * ```
 * settingsScreen { SettingsScreen(preferenceStyles = appStyles, onAction = { key -> handle(key) }) }
 * ```
 *
 * Owns [SettingsViewModel] and tracking. Loading on each composition entry refreshes row
 * summaries. The query remains with the list while a result opens beside it; Back clears it before
 * leaving the page.
 *
 * @param preferenceStyles The icon and colors of each root row, by the row's key.
 * @param onAction Runs a row's action by its key, returning whether it handled the click. When it
 *   did not, the row opens its destination instead.
 */
@Composable
fun SettingsScreen(
    preferenceStyles: Map<String, SettingsPreferenceStyle> = emptyMap(),
    onAction: (String) -> Boolean = { false },
) {
    val viewModel: SettingsViewModel = koinViewModel()
    val state: SettingsUiState by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalShellNavigator.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val telemetry = LocalTelemetry.current
    val graph = LocalShellGraph.current
    val capabilities = LocalShellCapabilities.current
    val resources = LocalResources.current
    val configuration = LocalConfiguration.current
    val currentOnAction by rememberUpdatedState(newValue = onAction)

    LaunchedEffect(key1 = Unit) {
        viewModel.onEvent(event = SettingsEvent.Load)
    }
    LaunchedEffect(graph, capabilities, resources, configuration) {
        viewModel.onEvent(
            event = SettingsEvent.SetSearchEnvironment(
                environment = SettingsSearchEnvironment(
                    capabilities = capabilities,
                    isRegistered = graph::contains,
                    resources = resources,
                ),
            ),
        )
    }

    val catalog = (state.catalog as? Loadable.Ready)?.value
    val config: SettingsConfig? = remember(catalog, preferenceStyles, resources, configuration) {
        catalog?.toSettingsConfig(
            resources = resources,
            styles = preferenceStyles,
            onAction = { key -> currentOnAction(key) },
        )
    }
    val results: List<SettingsPreference>? = remember(state.results, config) {
        val rootPreferences = config?.categories.orEmpty()
            .flatMap { it.preferences }
            .mapNotNull { preference -> preference.key?.let { key -> key to preference } }
            .toMap()
        state.results?.mapNotNull { result -> result.toSettingsPreference(rootPreferences = rootPreferences) }
    }
    ShellBackHandler(enabled = config != null && state.query.isNotEmpty()) {
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.onEvent(event = SettingsEvent.SetQuery(query = ""))
    }

    ScreenHost(screen = SETTINGS_SCREEN, status = state.catalog) {
        SettingsScreenContent(
            config = state.catalog.withConfig(config = config),
            contentPadding = contentPadding(),
            query = state.query,
            onQueryChange = { query -> viewModel.onEvent(event = SettingsEvent.SetQuery(query = query)) },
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
 * @param config The rows to draw, or the state that stands in for them.
 * @param query The search query; [onQueryChange] edits it.
 * @param results The rows the search found, or null while there is no query.
 * @param onPreferenceClick A row was tapped.
 * @param onRetry The empty or failure state's retry was tapped.
 */
@Composable
internal fun SettingsScreenContent(
    config: Loadable<SettingsConfig>,
    contentPadding: PaddingValues,
    query: String,
    onQueryChange: (String) -> Unit,
    results: List<SettingsPreference>?,
    onPreferenceClick: (SettingsPreference) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenStateHandler(
        state = config,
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

/** This state with [config], the rows the loaded catalog draws, in place of the catalog. */
private fun Loadable<*>.withConfig(config: SettingsConfig?): Loadable<SettingsConfig> = when (this) {
    is Loadable.Ready -> if (config != null) {
        Loadable.Ready(value = config, refreshing = refreshing, stale = stale)
    } else {
        Loadable.Loading
    }

    is Loadable.Empty -> this
    is Loadable.Failed -> this
    Loadable.Loading -> Loadable.Loading
}
