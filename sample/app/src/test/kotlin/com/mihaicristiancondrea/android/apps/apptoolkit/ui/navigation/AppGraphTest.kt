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

package com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation

import android.content.Intent
import android.net.Uri
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MaterialColorsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.ArticleDemoScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.ComponentsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.MeasureScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.QuickToolsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.constants.AppIntentActions
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.constants.AppNavigationConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.di.aboutModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.di.advancedSettingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.di.displaySettingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.di.privacyModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.di.themeSettingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.PaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AboutScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdsSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdvancedSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DeveloperOptionsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DiagnosticsSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DisplaySettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.HelpScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.LicensesScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.OnboardingScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PermissionsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PrivacySettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.SettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.StartupScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.SupportScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.ThemeSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.ui.navigation.toolkitGraph
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.koin.dsl.koinApplication
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

class AppGraphTest {

    private fun graph(
        showDebugPages: Boolean = false,
        onShowChangelog: () -> Unit = {},
    ): ShellGraph = appGraph(
        showDebugPages = showDebugPages,
        onShowChangelog = onShowChangelog,
    )

    private fun ShellGraph.drawerLinks() = drawer.filterIsInstance<DrawerEntry.Link>().map { it.key }

    @Test
    fun `the sample retains the optional bottom banner slot`() {
        assertNotNull(graph().banner)
        assertNotNull(graph(showDebugPages = true).banner)
    }

    @Test
    fun `the tabs are Quick Tools, Measure, then Play, and a launch opens on Quick Tools`() {
        val graph = graph()

        assertEquals(listOf(QuickToolsScreen, MeasureScreen, PlayScreen), graph.tabs.map { it.key })
        assertEquals(QuickToolsScreen, graph.start)
    }

    @Test
    fun `the tab keys keep the serial names and route ids saved before their rename`() {
        // Back stacks and the startup-page setting store these values: changing one loses saved state.
        val prefix = "com.mihaicristiancondrea.android.apps.apptoolkit.app.navigation"
        assertEquals("$prefix.ToolkitTilesScreen", QuickToolsScreen.serializer().descriptor.serialName)
        assertEquals("$prefix.NumbersScreen", MeasureScreen.serializer().descriptor.serialName)
        assertEquals("$prefix.PlayScreen", PlayScreen.serializer().descriptor.serialName)
        assertEquals("toolkit_tiles", QuickToolsScreen.ROUTE_ID)
        assertEquals("toolkit_numbers", MeasureScreen.ROUTE_ID)
        assertEquals("toolkit_play", PlayScreen.ROUTE_ID)
    }

    @Test
    fun `the stored start page maps to its tab`() = runTest {
        suspend fun startFor(stored: String): Any {
            val dataStore = mockk<DisplayPreferencesRepository>()
            every { dataStore.startupPage(default = QuickToolsScreen.ROUTE_ID) } returns flowOf(stored)
            return startKeyFor(dataStore.startupPage(default = QuickToolsScreen.ROUTE_ID).first())
        }

        assertEquals(QuickToolsScreen, startFor(AppNavigationConstants.LEGACY_APPS_ROUTE_ID))
        assertEquals(PlayScreen, startFor(PlayScreen.ROUTE_ID))
        assertEquals(MeasureScreen, startFor(MeasureScreen.ROUTE_ID))
        assertEquals(QuickToolsScreen, startFor(QuickToolsScreen.ROUTE_ID))
        // A blank value, or one a removed page left behind, opens the default tab.
        assertEquals(QuickToolsScreen, startFor(""))
        assertEquals(QuickToolsScreen, startFor("favorite_apps"))
    }

    @Test
    fun `every page the app opens is registered`() {
        val graph = graph(showDebugPages = true)
        val pages = listOf(
            SettingsScreen,
            DisplaySettingsScreen,
            ThemeSettingsScreen,
            PrivacySettingsScreen,
            DiagnosticsSettingsScreen,
            AdvancedSettingsScreen,
            AboutScreen,
            StartupScreen,
            OnboardingScreen,
            HelpScreen,
            SupportScreen,
            AdsSettingsScreen,
            PermissionsScreen,
            LicensesScreen,
            DeveloperOptionsScreen,
            ComponentsScreen,
        )

        pages.forEach { key -> assertTrue(graph.contains(key), "$key is not registered") }
        (graph.drawerLinks() + graph.overflow.filterIsInstance<DrawerEntry.Link>().map { it.key })
            .forEach { key -> assertTrue(graph.contains(key), "$key is linked but not registered") }
    }

    @Test
    fun `the components showcase is a debug page`() {
        val release = graph(showDebugPages = false)
        listOf(ComponentsScreen, ArticleDemoScreen(branded = false)).forEach { key ->
            assertFalse(release.contains(key), "$key is registered outside debug")
        }
        assertFalse(ComponentsScreen in release.drawerLinks())
        assertTrue(ComponentsScreen in graph(showDebugPages = true).drawerLinks())
    }

    @Test
    fun `the drawer ends with settings, help, updates and share, pinned to the bottom`() {
        val drawer = graph(showDebugPages = true).drawer
        val footer = drawer.takeLast(4)

        assertEquals(DrawerEntry.Spacer, drawer[drawer.size - 5])
        assertEquals(SettingsScreen, (footer[0] as DrawerEntry.Link).key)
        assertEquals(HelpScreen, (footer[1] as DrawerEntry.Link).key)
        assertEquals(NavigationR.string.updates, (footer[2] as DrawerEntry.Action).label)
        assertEquals(NavigationR.string.share, (footer[3] as DrawerEntry.Action).label)
        // The debug page comes first, and developer options are reached from Advanced.
        assertEquals(ComponentsScreen, (drawer.first() as DrawerEntry.Link).key)
        assertFalse(DeveloperOptionsScreen in graph().drawerLinks())
    }

    @Test
    fun `the updates entry opens the changelog`() {
        var shown = false
        val updates = graph(onShowChangelog = { shown = true }).drawer
            .filterIsInstance<DrawerEntry.Action>()
            .single { it.label == NavigationR.string.updates }

        updates.onClick(mockk(relaxed = true))

        assertTrue(shown)
    }

    @Test
    fun `the overflow menu offers support`() {
        assertEquals(
            listOf(SupportScreen),
            graph().overflow.filterIsInstance<DrawerEntry.Link>().map { it.key },
        )
    }

    @Test
    fun `the settings list is a list page and its categories open beside it`() {
        val graph = graph()

        assertEquals(PaneRole.List, graph.destination(SettingsScreen).paneRole)
        listOf(DisplaySettingsScreen, PrivacySettingsScreen, AdvancedSettingsScreen, AboutScreen).forEach { key ->
            assertEquals(PaneRole.Detail, graph.destination(key).paneRole, "$key")
        }
    }

    @Test
    fun `every settings search result opens a page the app registers`() {
        val koin = koinApplication {
            modules(displaySettingsModule, themeSettingsModule, privacyModule, aboutModule, advancedSettingsModule)
        }.koin
        val graph = graph()
        val dataSources = koin.getAll<SettingsSearchDataSource>()
        val context = SettingsSearchContext(capabilities = graph.toShellCapabilities())

        assertEquals(5, dataSources.size)
        assertEquals(emptyList(), dataSources.flatMap { it.searchEntries(context) }.map { it.destination }.filterNot(graph::contains))
    }

    @Test
    fun `the first-launch screens are start screens`() {
        assertTrue(graph().startOptions.containsAll(listOf(StartupScreen, OnboardingScreen)))
    }

    @Test
    fun `system application preferences open the settings page`() {
        val preferences = mockk<Intent> { every { action } returns Intent.ACTION_APPLICATION_PREFERENCES }

        assertEquals(SettingsScreen, graph().keyFor(preferences))
        assertEquals(SettingsScreen, graph(showDebugPages = true).keyFor(preferences))
    }

    @Test
    fun `the host can override the system application preferences destination`() {
        val graph = toolkitGraph(appTitle = android.R.string.ok) {
            start(SettingsScreen)
            deepLinks { action(Intent.ACTION_APPLICATION_PREFERENCES) { AboutScreen } }
        }
        val preferences = mockk<Intent> { every { action } returns Intent.ACTION_APPLICATION_PREFERENCES }

        assertEquals(AboutScreen, graph.keyFor(preferences))
    }

    @Test
    fun `the settings shortcut opens the settings page`() {
        val shortcut = mockk<Intent> { every { action } returns AppIntentActions.ACTION_OPEN_SETTINGS }
        val launcher = mockk<Intent> { every { action } returns Intent.ACTION_MAIN }

        assertEquals(SettingsScreen, graph().keyFor(shortcut))
        assertNull(graph().keyFor(launcher))
    }

    @Test
    fun `a Paint Chips chip does not push a navigation page onto the shell graph`() {
        val uri = mockk<Uri> {
            every { scheme } returns MaterialColorsLink.SCHEME
            every { host } returns MaterialColorsLink.HOST
            every { pathSegments } returns listOf("A2", "700")
        }
        val chip = mockk<Intent> {
            every { action } returns MaterialColorsLink.ACTION_OPEN_SYSTEM_COLOR
            every { data } returns uri
        }

        assertNull(graph().keyFor(chip))
        assertNull(graph().entryPointFor(chip))
    }

    @Test
    fun `the App Icons widget arrow opens Quick Tools as an app icons widget entry`() {
        val uri = mockk<Uri> {
            every { scheme } returns MoreAppsLink.SCHEME
            every { host } returns MoreAppsLink.HOST
            every { pathSegments } returns emptyList()
        }
        val arrow = mockk<Intent> {
            every { action } returns MoreAppsLink.ACTION_OPEN_MORE_APPS
            every { data } returns uri
        }
        val unrelated = mockk<Intent> {
            every { action } returns Intent.ACTION_VIEW
            every { data } returns uri
        }

        assertEquals(QuickToolsScreen, graph().keyFor(arrow))
        assertEquals(AppNavigationConstants.APP_ICONS_ENTRY_POINT, graph().entryPointFor(arrow))
        assertNull(graph().keyFor(unrelated))
    }
}
