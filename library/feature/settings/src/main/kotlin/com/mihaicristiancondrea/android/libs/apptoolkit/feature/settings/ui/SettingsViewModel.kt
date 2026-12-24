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

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.constants.SettingsStateConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toFailed
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.UiText
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.repositories.SettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.analytics.SETTINGS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.constants.SettingsLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.constants.SettingsOperationNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.contracts.SettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.SettingsSearchIndex
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.mappers.UnregisteredSearchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.mappers.toSearchRows
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchEnvironment
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.states.SettingsUiState
import kotlinx.coroutines.Job

/**
 * Loads the host's root settings and searches them, with every settings page's rows, from one
 * [SettingsRepository].
 *
 * A catalog with no row is [Loadable.Empty]; a data source that throws is [Loadable.Failed],
 * reported to telemetry. Reloading when already [Loadable.Ready] refreshes rows in place without
 * flashing [Loadable.Loading].
 *
 * The search index is built on the first non-blank query, from the catalog and the
 * [SettingsSearchEnvironment] the screen sends, and rebuilt when either changes. The query is kept
 * in [savedStateHandle].
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    telemetryRepository: TelemetryRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val onUnregisteredSearchResult: UnregisteredSearchResult = ::logUnregisteredSearchResult,
) : LoggedScreenViewModel<SettingsUiState, SettingsEvent>(
    initialState = SettingsUiState(query = savedStateHandle.get<String>(SettingsStateConstants.QUERY_KEY).orEmpty()),
    telemetryRepository = telemetryRepository,
    screenName = SETTINGS_SCREEN.name,
    viewModelName = "SettingsViewModel",
) {
    private var loadJob: Job? = null
    private var searchEnvironment: SettingsSearchEnvironment? = null
    private var searchIndex: SettingsSearchIndex? = null

    override fun handleEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.Load -> loadSettings()
            is SettingsEvent.SetQuery -> setQuery(query = event.query)
            is SettingsEvent.SetSearchEnvironment -> {
                searchEnvironment = event.environment
                searchIndex = null
                updateResults()
            }
        }
    }

    /** Loads or refreshes the root settings from [settingsRepository]. */
    private fun loadSettings() {
        loadJob = loadJob.restart {
            launchReport(
                action = SettingsOperationNames.LOAD_SETTINGS,
                onError = { error -> setState { copy(catalog = error.toFailed(), results = null) } },
            ) {
                if (state.value.catalog !is Loadable.Ready) {
                    setState { copy(catalog = Loadable.Loading) }
                }
                val loaded = settingsRepository.settingsCatalog()
                val content = if (loaded.categories.none { it.entries.isNotEmpty() }) {
                    Loadable.Empty(
                        message = UiText.StringResource(resourceId = R.string.error_no_settings_found),
                    )
                } else {
                    Loadable.Ready(value = loaded)
                }
                if (content != state.value.catalog) {
                    searchIndex = null
                }
                setState { copy(catalog = content) }
                updateResults()
            }
        }
    }

    private fun setQuery(query: String) {
        savedStateHandle[SettingsStateConstants.QUERY_KEY] = query
        setState { copy(query = query) }
        updateResults()
    }

    /** Searches for the current query, or clears the results when there is nothing to search. */
    private fun updateResults() {
        val query = state.value.query
        val results = if (query.isBlank()) null else searchIndex()?.matching(query = query)
        setState { copy(results = results) }
    }

    /** The index for the loaded catalog and the screen's environment; its rows build on first use. */
    private fun searchIndex(): SettingsSearchIndex? {
        searchIndex?.let { return it }
        val catalog = (state.value.catalog as? Loadable.Ready)?.value ?: return null
        val environment = searchEnvironment ?: return null
        return SettingsSearchIndex {
            val context = SettingsSearchContext(capabilities = environment.capabilities.toShellCapabilities())
            catalog.toSearchRows(environment = environment, onUnregistered = onUnregisteredSearchResult) +
                settingsRepository.searchEntries(context = context)
                    .toSearchRows(environment = environment, onUnregistered = onUnregisteredSearchResult)
        }.also { searchIndex = it }
    }
}

private fun logUnregisteredSearchResult(destination: NavKey, title: String?, keptForAction: Boolean) {
    val outcome = if (keptForAction) "kept for its action, without the fallback" else "left out"
    Log.w(
        SettingsLogTags.SETTINGS_SEARCH,
        "Settings search result \"$title\" opens ${destination::class.qualifiedName}, which the graph does not register: $outcome.",
    )
}
