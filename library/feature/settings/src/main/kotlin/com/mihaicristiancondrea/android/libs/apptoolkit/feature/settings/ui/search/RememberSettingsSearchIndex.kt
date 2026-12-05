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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.search

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsSearchProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.constants.SettingsLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellGraph
import org.koin.compose.getKoin

/**
 * Caches an index for the current settings, the app's graph and capabilities, and the resource
 * configuration; a locale change rebuilds the resolved search text. The providers receive the
 * graph and capabilities the settings pages read, from `ShellHost`.
 */
@Composable
internal fun rememberSettingsSearchIndex(config: SettingsConfig): SettingsSearchIndex {
    val graph = LocalShellGraph.current
    val capabilities = LocalShellCapabilities.current
    val koin = getKoin()
    val resources = LocalResources.current
    val configuration = LocalConfiguration.current
    return remember(config, graph, capabilities, koin, resources, configuration) {
        SettingsSearchIndex {
            searchRows(
                config = config,
                providers = koin.getAll<SettingsSearchProvider>(),
                context = SettingsSearchContext(graph = graph, capabilities = capabilities),
                string = resources::getString,
                onUnregistered = ::logUnregistered,
            )
        }
    }
}

private fun logUnregistered(destination: NavKey, title: String?, keptForAction: Boolean) {
    val outcome = if (keptForAction) "kept for its action, without the fallback" else "left out"
    Log.w(
        SettingsLogTags.SETTINGS_SEARCH,
        "Settings search result \"$title\" opens ${destination::class.qualifiedName}, which the graph does not register: $outcome.",
    )
}
