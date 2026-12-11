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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.mappers

import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.SettingsSearchIndex
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchEnvironment
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.transformers.normalizedForSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.mappers.resolve
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreference

/** Reports a result whose page the graph does not register, and whether it was kept for its action. */
internal typealias UnregisteredSearchResult = (destination: NavKey, title: String?, keptForAction: Boolean) -> Unit

/**
 * The root rows the search looks through, found by their title and summary.
 *
 * No result opens a page the graph does not register. A row that only opens one is left out. A row
 * with an action keeps it, since the action may handle the click, but loses the unregistered
 * fallback in its result; the list itself is unchanged. Each such row is reported to
 * [onUnregistered], with whether it was kept.
 */
internal fun SettingsCatalog.toSearchRows(
    environment: SettingsSearchEnvironment,
    onUnregistered: UnregisteredSearchResult = { _, _, _ -> },
): List<SettingsSearchIndex.Row> = categories.flatMap { it.entries }.mapNotNull { entry ->
    val destination = entry.destination
    val title = entry.title.resolve(resources = environment.resources)
    val result = when {
        destination == null || environment.isRegistered(destination) ->
            SettingsSearchResult.Root(key = entry.key, destination = destination)

        entry.action != null -> SettingsSearchResult.Root(key = entry.key, destination = null)
        else -> null
    }
    if (destination != null && result?.destination != destination) {
        onUnregistered(destination, title, result != null)
    }
    result?.let {
        SettingsSearchIndex.Row(
            result = it,
            text = searchText(title, entry.summary?.resolve(resources = environment.resources)),
        )
    }
}

/**
 * The settings pages' rows the search looks through, found by their title, summary and page.
 * A row whose page the graph does not register is left out and reported to [onUnregistered]; a
 * summary that does not resolve is not searched.
 */
internal fun List<SettingsSearchEntry>.toSearchRows(
    environment: SettingsSearchEnvironment,
    onUnregistered: UnregisteredSearchResult = { _, _, _ -> },
): List<SettingsSearchIndex.Row> {
    val resources = environment.resources
    return filter { entry ->
        environment.isRegistered(entry.destination).also { registered ->
            if (!registered) {
                val title = runCatching { resources.getString(entry.title) }.getOrNull()
                onUnregistered(entry.destination, title, false)
            }
        }
    }.map { entry ->
        val title = resources.getString(entry.title)
        val section = resources.getString(entry.section)
        val summary = entry.summary?.let { id -> runCatching { resources.getString(id) }.getOrNull() }
        SettingsSearchIndex.Row(
            result = SettingsSearchResult.Page(
                key = "search_${entry.destination}_${entry.title}",
                title = title,
                section = section,
                destination = entry.destination,
            ),
            text = searchText(title, summary, section),
        )
    }
}

/**
 * The row this result draws. A root result reuses the settings screen's own row from
 * [rootPreferences], with its icon, colors and action; a page result shows its page under the title.
 */
internal fun SettingsSearchResult.toSettingsPreference(
    rootPreferences: Map<String, SettingsPreference>,
): SettingsPreference? = when (this) {
    is SettingsSearchResult.Root -> rootPreferences[key]?.copy(destination = destination)
    is SettingsSearchResult.Page -> SettingsPreference(
        key = key,
        title = title,
        summary = section,
        destination = destination,
    )
}

private fun searchText(vararg parts: String?): String =
    parts.filterNotNull().joinToString(separator = " ").normalizedForSearch()
