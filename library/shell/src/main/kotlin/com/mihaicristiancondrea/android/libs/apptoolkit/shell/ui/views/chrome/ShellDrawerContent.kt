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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.views.chrome

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.MediumVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.currentBadge
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.opens
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.splitAtSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationCallbacks

/**
 * The contents of the modal drawer ([showTabs] false: the navigation bar already has the tabs)
 * and of the permanent drawer ([showTabs] true).
 */
@Composable
internal fun ColumnScope.ShellDrawerContent(
    graph: ShellGraph,
    selectedIndex: Int,
    showTabs: Boolean,
    callbacks: NavigationCallbacks,
    /** The drawer entry whose page is open beside the drawer, drawn as selected. */
    selectedEntry: NavKey? = null,
) {
    val (top, footer) = remember(graph.drawer) { graph.drawer.splitAtSpacer() }
    DrawerHeader(graph)
    PinnedFooterColumn(
        modifier = Modifier.weight(1f),
        top = {
            if (showTabs) {
                graph.tabs.forEachIndexed { index, tab ->
                    DrawerRow(
                        label = tab.label,
                        icon = tab.icon,
                        selectedIcon = tab.selectedIcon,
                        selected = index == selectedIndex,
                        badge = tab.currentBadge(),
                        onClick = { callbacks.onTabClick(index) },
                    )
                }
                if (top.isNotEmpty()) {
                    HorizontalDivider(
                        Modifier.padding(
                            horizontal = MaterialTheme.spacing.extraLarge,
                            vertical = MaterialTheme.spacing.small,
                        ),
                    )
                }
            }
            top.forEach { entry -> DrawerEntryRow(entry, callbacks, entry.opens(selectedEntry)) }
        },
        footer = {
            footer.forEach { entry -> DrawerEntryRow(entry, callbacks, entry.opens(selectedEntry)) }
            MediumVerticalSpacer()
        },
    )
}
