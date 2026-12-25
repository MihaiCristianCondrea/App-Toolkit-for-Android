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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.DeepLink

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.Destination
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.DestinationKind
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.PaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.NavigationDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.ShellPlayer
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.ShellTab
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.ShellHomeScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.ScreenTransition
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.ShellTransitions
import kotlin.reflect.KClass

/**
 * The complete description of an app: its tabs, drawer, pages and bottom accessories.
 *
 * Features add their pages with registration functions on [ShellGraphBuilder]; the host builds the
 * graph once and hands it to the shell.
 */
@Immutable
class ShellGraph internal constructor(
    @param:StringRes val appTitle: Int,
    /** The app's mark, shown beside [appTitle] where the navigation names the app. */
    val appIcon: IconSource?,
    /** The roots of the shell, in the order they are added. */
    val tabs: List<ShellTab>,
    /** The navigation drawer's entries, top to bottom, the footer last. */
    val drawer: List<DrawerEntry>,
    /** The app bar's overflow menu on the tabs' roots. Empty draws no menu button. */
    val overflow: List<DrawerEntry>,
    /** Host content above the navigation bar, or null when the app declares none. */
    val banner: (@Composable () -> Unit)?,
    /** The player that docks above the navigation bar, or null when the app declares none. */
    val player: ShellPlayer?,
    /** The default transition of each kind of destination, and per navigation layout. */
    val transitions: ShellTransitions,
    /**
     * Where the app opens: a tab, which shows the shell on it, or a page, shown on its own before
     * the shell as a start screen. The first tab unless the app says otherwise.
     */
    val start: NavKey,
    /** The start screens a start screen choice offers besides the tabs. */
    val startScreens: List<NavKey>,
    /** The app's defaults the graph was built with; `ShellHost` takes its layout policy from them. */
    val defaults: NavigationDefaults,
    /** Turns intents the app receives into destinations; see [ShellGraphBuilder.deepLinks]. */
    private val deepLinks: List<DeepLink>,
    private val destinations: Map<KClass<out NavKey>, Destination<*>>,
) {
    init {
        /**
         * A graph with no tabs starts and exits from its page entry point without entering the
         * shell.
         */
        require(tabs.isNotEmpty() || destinationOrNull(start)?.kind == DestinationKind.Page) {
            "A shell needs at least one tab, or a page to start on."
        }
        tabs.forEach { tab ->
            require(destinationOrNull(tab.key)?.kind == DestinationKind.Tab) {
                "${tab.key} is listed as a tab but was not registered with tab()."
            }
        }
        (startScreens + start).forEach { key ->
            val kind = destinationOrNull(key)?.kind
            require(kind == DestinationKind.Tab || kind == DestinationKind.Page) {
                "$key cannot be where the app starts: register it with tab() or page()."
            }
        }
    }

    /**
     * The destination [intent] asks for, from the first deep link whose key the graph registers,
     * or null when none does. A link that returns a key the graph does not register is skipped.
     */
    fun keyFor(intent: Intent): NavKey? = linkFor(intent)?.second

    /**
     * The entry point of the deep link that [keyFor] answers [intent] with, such as `shortcut`, or
     * null when no link opens a destination for it.
     */
    fun entryPointFor(intent: Intent): String? = linkFor(intent)?.first

    private fun linkFor(intent: Intent): Pair<String, NavKey>? = deepLinks.asSequence()
        .mapNotNull { link -> link.key(intent)?.let { key -> link.entryPoint to key } }
        .firstOrNull { (_, key) -> key == ShellHomeScreen || contains(key) }

    /** Every place the app can start: the tabs, then the start screens. */
    val startOptions: List<NavKey> get() = tabs.map { it.key } + startScreens

    /** The first tab, or null in a graph of pages only. */
    val startTab: NavKey? get() = tabs.firstOrNull()?.key

    /** The index of the tab whose key equals [key], or -1 when no tab does. Tabs match by instance. */
    fun tabIndexOf(key: NavKey): Int = tabs.indexOfFirst { it.key == key }

    /**
     * Whether [key] can be navigated to: its class is registered and, for a tab, it is the
     * registered instance.
     */
    fun contains(key: NavKey): Boolean = destinationOrNull(key) != null

    /**
     * Whether [key] has a place of its own in the navigation: a link of the [drawer] opens it. A
     * detail does not count, since it shows beside its list, which is the one the navigation marks.
     */
    fun isInNavigation(key: NavKey): Boolean =
        drawer.any { entry -> entry is DrawerEntry.Link && entry.key == key } &&
            destinationOrNull(key)?.paneRole != PaneRole.Detail

    /** How many destinations the graph registers, tabs included. */
    internal val destinationCount: Int
        get() = destinations.size

    /** Whether some page is drawn in the shell's page frame, with its app bar. */
    internal val hasFramedPages: Boolean
        get() = destinations.values.any { it.kind == DestinationKind.Page && it.scaffold && it.title != null }

    /**
     * The destination registered for [key]: by its class, except for a tab, which is matched by
     * the instance given to `tab()`.
     *
     * @throws IllegalStateException when [key] is not registered.
     */
    @Suppress("UNCHECKED_CAST")
    fun destination(key: NavKey): Destination<NavKey> =
        checkNotNull(destinationOrNull(key)) {
            if (destinations[key::class]?.kind == DestinationKind.Tab) {
                "$key is not a registered tab. Tabs are matched by instance: use the key given to tab()."
            } else {
                "No destination is registered for ${key::class.qualifiedName}. Register it in the shell graph."
            }
        } as Destination<NavKey>

    /** The transition [key] enters and leaves with in [layout]. */
    fun transitionOf(key: NavKey, layout: ShellLayoutMode): ScreenTransition {
        val destination = destinationOrNull(key) ?: return transitions.pages
        return transitions.resolve(destination.kind, destination.transition, layout)
    }

    /**
     * Tabs are matched by instance, like [tabIndexOf]: another instance of a tab's class is not a
     * destination.
     */
    private fun destinationOrNull(key: NavKey): Destination<*>? {
        if (key == ShellHomeScreen) return null
        val destination = destinations[key::class] ?: return null
        if (destination.kind == DestinationKind.Tab && tabIndexOf(key) < 0) return null
        return destination
    }
}

/**
 * Builds a [ShellGraph]: an app's tabs, children, pages, drawer, overflow menu, start screens and
 * deep links.
 *
 * ```
 * val graph = shellGraph(appTitle = R.string.app_name) {
 *     tab(HomeScreen, R.string.home, IconSource.Vector(Icons.Outlined.Home)) { HomeScreen() }
 *     child<ItemScreen>(title = { it.name }) { ItemScreen(it) }
 *     drawer { settings(); spacer(); link(HelpScreen, R.string.help, IconSource.Vector(Icons.Outlined.Help)) }
 * }
 * ```
 *
 * `:library:apptoolkit`'s `toolkitGraph { }` wraps this and adds the Toolkit's own pages.
 */
fun shellGraph(
    @StringRes appTitle: Int,
    appIcon: IconSource? = null,
    defaults: NavigationDefaults = NavigationDefaults(),
    builder: ShellGraphBuilder.() -> Unit,
): ShellGraph = ShellGraphBuilder(appTitle, appIcon, defaults).apply(builder).build()
