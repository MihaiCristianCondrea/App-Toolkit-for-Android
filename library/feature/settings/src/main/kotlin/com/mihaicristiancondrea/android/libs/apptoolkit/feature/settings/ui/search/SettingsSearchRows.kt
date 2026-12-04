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

import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsSearchProvider

/**
 * The rows the search looks through: the host's own rows, then every provider's, in Koin's order.
 *
 * Every provider lists its rows for [context]. No result navigates to a destination the context's
 * graph does not register. A provider's row for one is left out, and so is a host row that only
 * opens one. A host row with an action keeps it, since the action may handle the click, but loses
 * the unregistered fallback in its search result; the list itself is unchanged. Each such row is
 * reported to [onUnregistered], with whether it was kept.
 *
 * Provider rows with the same title and destination appear once, the first provider's.
 */
internal fun searchRows(
    config: SettingsConfig,
    providers: List<SettingsSearchProvider>,
    context: SettingsSearchContext,
    string: (Int) -> String,
    onUnregistered: (destination: NavKey, title: String?, keptForAction: Boolean) -> Unit = { _, _, _ -> },
): List<SettingsSearchIndex.Row> {
    val graph = context.graph
    val hostRows = config.categories.flatMap { it.preferences }.mapNotNull { preference ->
        val destination = preference.destination
        val searchable = when {
            destination == null || graph.contains(key = destination) -> preference
            preference.action != null -> preference.copy(destination = null)
            else -> null
        }
        if (destination != null && searchable !== preference) {
            onUnregistered(destination, preference.title, searchable != null)
        }
        searchable?.let { row ->
            SettingsSearchIndex.Row(
                preference = row,
                text = searchText(row.title, row.summary),
            )
        }
    }
    val pageRows = providers
        .flatMap { it.entries(context = context) }
        .filter { entry ->
            graph.contains(key = entry.destination).also { registered ->
                if (!registered) {
                    val title = runCatching { string(entry.title) }.getOrNull()
                    onUnregistered(entry.destination, title, false)
                }
            }
        }
        .distinctBy { it.title to it.destination }
        .map { entry ->
            val title = string(entry.title)
            val section = string(entry.section)
            val summary = entry.summary?.let { id -> runCatching { string(id) }.getOrNull() }
            SettingsSearchIndex.Row(
                preference = SettingsPreference(
                    key = "search_${entry.destination}_${entry.title}",
                    title = title,
                    summary = section,
                    destination = entry.destination,
                ),
                text = searchText(title, summary, section),
            )
        }
    return hostRows + pageRows
}

private fun searchText(vararg parts: String?): String =
    parts.filterNotNull().joinToString(separator = " ").normalizedForSearch()
