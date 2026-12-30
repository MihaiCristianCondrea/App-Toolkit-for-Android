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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.constants.SettingsSearchConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.transformers.normalizedForSearch

/**
 * Everything the settings search looks through, resolved to text once: the host's root rows, and
 * the rows every settings page registers as a settings search data source.
 *
 * The rows are built on the first real search, not when the settings open: most visits never
 * search, and building means resolving and normalising every row of every settings page.
 */
internal class SettingsSearchIndex(buildRows: () -> List<Row>) {

    private val rows: List<Row> by lazy(mode = LazyThreadSafetyMode.NONE, initializer = buildRows)

    /** One searchable row, shown as [result], found by [text]. */
    class Row(val result: SettingsSearchResult, val text: String)

    /**
     * The rows whose title, summary or page hold every word of [query], ignoring case and
     * accents, in the order the pages list them.
     */
    fun matching(query: String): List<SettingsSearchResult> {
        val words = query.normalizedForSearch().split(regex = SettingsSearchConstants.WHITESPACE).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        return rows.filter { row -> words.all { it in row.text } }.map { it.result }
    }
}
