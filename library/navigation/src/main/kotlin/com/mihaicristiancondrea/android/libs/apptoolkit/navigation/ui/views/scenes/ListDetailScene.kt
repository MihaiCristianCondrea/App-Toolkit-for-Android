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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene

/**
 * A list page with the detail opened from it beside it, or with a placeholder until one is.
 *
 * The scene draws one app bar across both panes, the list's title over the list and the detail's
 * over the detail, instead of letting each page draw its own. Between the panes sits a separator
 * the person can drag to resize them. Dragging it most of the way to the end closes the detail,
 * and the back gesture on a detail does the same thing under the finger: the separator follows the
 * gesture toward the end, the detail sliding out with it, and settles back once the detail closes.
 *
 * The scene is keyed by the list, so opening, switching or closing details never moves the page as
 * a whole. Entering and leaving the list still uses the page transitions, like any other page.
 *
 * The scene, its list and detail metadata and its width-gated strategy are adapted from the
 * list-detail scene recipe in [android/nav3-recipes](https://github.com/android/nav3-recipes),
 * Apache License 2.0. The shared app bar, the separator and slide to pop are the shell's; the
 * separator follows the "slide to pop" animation in *3 unique predictive back animations you can
 * create with the Navigation Events library* (tunjid.com).
 */
data class ListDetailScene<T : Any>(
    override val key: Any,
    val listEntry: NavEntry<T>,
    val detailEntry: NavEntry<T>?,
    override val previousEntries: List<NavEntry<T>>,
    private val onBack: () -> Unit,
    /**
     * Whether the scene is a window of its own, with the shared app bar, as pages are; false
     * inside a tab, under the shell's app bar.
     */
    private val framed: Boolean = true,
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOfNotNull(listEntry, detailEntry)

    override val content: @Composable () -> Unit = {
        val layout: @Composable () -> Unit = {
            ListDetailLayout(
                listEntry = listEntry,
                detailEntry = detailEntry,
                closeDetail = onBack,
                // Back pops one page at a time; the list's back arrow closes the detail with it.
                closeList = { repeat(entries.size) { onBack() } },
                framed = framed,
            )
        }
        if (framed) PageSurface(layout) else layout()
    }

    object DetailPlaceholderKey : NavMetadataKey<@Composable () -> Unit>
}
