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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.data.models.ShellCapabilities

/** Capabilities exposed to the shell's Compose content. */
@Immutable
@JvmInline
value class ShellCapabilitiesUiModel internal constructor(
    internal val capabilities: ShellCapabilities,
) {
    /** Number of tabs declared by the host. */
    val tabCount: Int get() = capabilities.tabCount

    /** Number of places the host can start. */
    val startOptionCount: Int get() = capabilities.startOptionCount

    /** Whether the graph declares a bottom banner. */
    val declaresBanner: Boolean get() = capabilities.declaresBanner

    /** Whether the graph declares a player. */
    val declaresPlayer: Boolean get() = capabilities.declaresPlayer

    /** Whether any page uses the shell's page frame. */
    val hasFramedPages: Boolean get() = capabilities.hasFramedPages

    /** Whether the policy uses a bottom bar at any window size. */
    val layoutReachesBottomBar: Boolean get() = capabilities.layoutReachesBottomBar

    /** Whether the policy uses a rail or permanent drawer at any window size. */
    val layoutReachesWideNavigation: Boolean get() = capabilities.layoutReachesWideNavigation

    /** Whether the host hides the bottom bar when there is one tab. */
    val hideSingleTabBottomBar: Boolean get() = capabilities.hideSingleTabBottomBar

    /** Whether the app navigates between tabs, so the shell draws navigation chrome. */
    val hasTabs: Boolean get() = capabilities.hasTabs

    /** Whether there is more than one tab to move between. */
    val hasMultipleTabs: Boolean get() = capabilities.hasMultipleTabs

    /** Whether the declared tabs need a bottom bar, including in a forced phone layout. */
    val hasBottomNavigationTabs: Boolean get() = capabilities.hasBottomNavigationTabs

    /** Whether the app shows its tabs in a bottom navigation bar on some window. */
    val usesBottomNavigation: Boolean get() = capabilities.usesBottomNavigation

    /** Whether the app shows its tabs in a rail or permanent drawer on some window. */
    val usesWideNavigation: Boolean get() = capabilities.usesWideNavigation

    /** Whether some app bar is drawn by the shell: the tabs' own, or a framed page's. */
    val hasShellTopBars: Boolean get() = capabilities.hasShellTopBars

    /** Whether the banner can be shown: it is declared, and docks on the tabs' navigation bar. */
    val hasBanner: Boolean get() = capabilities.hasBanner

    /** Whether the player can be shown: it is declared, and docks in the tabs' chrome. */
    val hasPlayer: Boolean get() = capabilities.hasPlayer

    /** Whether the app has a bottom accessory to show or hide. */
    val hasAccessories: Boolean get() = capabilities.hasAccessories

    /** Whether the app can start in more than one place. */
    val hasMultipleStartOptions: Boolean get() = capabilities.hasMultipleStartOptions

    /** Whether the layout policy limits how wide content grows. */
    val hasContentWidthLimit: Boolean get() = capabilities.hasContentWidthLimit

    /** Whether the app has more than one destination to move between. */
    val hasBackNavigation: Boolean get() = capabilities.hasBackNavigation
}
