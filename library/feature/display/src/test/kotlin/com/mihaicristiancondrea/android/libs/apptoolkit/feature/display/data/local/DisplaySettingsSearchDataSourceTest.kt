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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestination
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestinations
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.data.transformers.displayRows
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutPolicy
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DisplaySettingsScreen
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class DisplaySettingsSearchDataSourceTest {

    private data object First : NavKey
    private data object Second : NavKey
    private data object Third : NavKey

    private val startup = StartupDestinations(
        destinations = listOf(StartupDestination(route = "first", label = 1), StartupDestination(route = "second", label = 2)),
    )
    private val singleStartup = StartupDestinations(destinations = listOf(StartupDestination(route = "first", label = 1)))

    private fun graph(tabs: Int): ShellGraph = shellGraph(appTitle = 0) {
        val icon = IconSource.Vector(Icons.Outlined.Home)
        if (tabs >= 1) tab(First, 0, icon) {}
        if (tabs >= 2) tab(Second, 0, icon) {}
        if (tabs >= 3) tab(Third, 0, icon) {}
        page<DisplaySettingsScreen> {}
        if (tabs == 0) start(DisplaySettingsScreen)
    }

    private fun context(tabs: Int, policy: ShellLayoutPolicy = ShellLayoutPolicy()): SettingsSearchContext {
        val graph = graph(tabs)
        return SettingsSearchContext(graph.toShellCapabilities(policy = policy))
    }

    private fun StartupDestinations?.count(): Int = this?.destinations?.size ?: 0

    private fun entry(title: Int, summary: Int? = null) =
        SettingsSearchEntry(title = title, section = R.string.display, destination = DisplaySettingsScreen, summary = summary)

    @Test
    fun `the search lists exactly the rows the page shows, for every app`() {
        val contexts = listOf(
            context(tabs = 0),
            context(tabs = 1),
            context(tabs = 3),
            context(tabs = 3, policy = ShellLayoutPolicy(railFrom = 0.dp)),
        )
        for (context in contexts) {
            for (destinations in listOf(null, singleStartup, startup)) {
                for (sdkInt in listOf(Build.VERSION_CODES.R, Build.VERSION_CODES.S)) {
                    val page = displayRows(context.capabilities, destinations.count(), sdkInt).map { it.title }
                    val search = DisplaySettingsSearchDataSource(destinations.count(), sdkInt).searchEntries(context).map { it.title }

                    assertEquals(page, search, "${context.capabilities} with $destinations on $sdkInt")
                }
            }
        }
    }

    @Test
    fun `with several tabs on Android 12 every display row is searchable, in the page's order`() {
        assertEquals(
            listOf(
                entry(R.string.dark_theme),
                entry(R.string.dynamic_colors, R.string.summary_preference_settings_dynamic_colors),
                entry(R.string.bounce_buttons, R.string.summary_preference_settings_bounce_buttons),
                entry(R.string.startup_page, R.string.summary_preference_settings_startup_page),
                entry(R.string.show_labels_on_bottom_bar, R.string.summary_preference_settings_show_labels_on_bottom_bar),
                entry(R.string.language, R.string.summary_preference_settings_language),
            ),
            DisplaySettingsSearchDataSource(startup.count(), Build.VERSION_CODES.S).searchEntries(context(tabs = 3)),
        )
    }

    @Test
    fun `one tab and one destination offer neither the labels nor the startup page`() {
        val titles = DisplaySettingsSearchDataSource(singleStartup.count(), Build.VERSION_CODES.S).searchEntries(context(tabs = 1)).map { it.title }

        assertEquals(listOf(R.string.dark_theme, R.string.dynamic_colors, R.string.bounce_buttons, R.string.language), titles)
    }
}
