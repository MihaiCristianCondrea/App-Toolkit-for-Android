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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers

import androidx.compose.ui.unit.isSpecified
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.data.models.ShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellCapabilitiesUiModel
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutPolicy
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph

/** Reads the capabilities declared by this graph and [policy]. */
fun ShellGraph.toShellCapabilities(policy: ShellLayoutPolicy = ShellLayoutPolicy()): ShellCapabilities =
    ShellCapabilities(
        tabCount = tabs.size,
        startOptionCount = startOptions.size,
        declaresBanner = banner != null,
        declaresPlayer = player != null,
        hasFramedPages = hasFramedPages,
        hasBackNavigation = destinationCount > 1,
        layoutReachesBottomBar = policy.reachesBottomBar,
        layoutReachesWideNavigation = policy.reachesWideNavigation,
        hasContentWidthLimit = policy.contentMaxWidth.isSpecified,
        hideSingleTabBottomBar = policy.hideSingleTabBottomBar,
    )

/** Presents the declared capabilities to shell UI. */
fun ShellCapabilities.toShellCapabilitiesUiModel(): ShellCapabilitiesUiModel =
    ShellCapabilitiesUiModel(capabilities = this)

/** Returns the declared capabilities for a data-layer operation. */
fun ShellCapabilitiesUiModel.toShellCapabilities(): ShellCapabilities = capabilities
