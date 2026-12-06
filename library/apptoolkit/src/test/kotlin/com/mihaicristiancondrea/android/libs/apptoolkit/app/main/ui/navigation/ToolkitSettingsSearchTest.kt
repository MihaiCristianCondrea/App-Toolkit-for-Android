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

package com.mihaicristiancondrea.android.libs.apptoolkit.app.main.ui.navigation

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.di.aboutModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.di.advancedSettingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.di.displaySettingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.di.privacyModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.repositories.SettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.di.settingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.di.themeSettingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdsSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PermissionsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PrivacySettingsScreen
import org.junit.jupiter.api.Test
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The Toolkit's own settings search data sources, checked against the graph `toolkitGraph` builds,
 * and how a host adds to and replaces them through Koin.
 */
class ToolkitSettingsSearchTest {

    private data object Home : NavKey

    private val graph = toolkitGraph(appTitle = 0) { tab(Home, 0, IconSource.Vector(Icons.Outlined.Home)) {} }
    private val context = SettingsSearchContext(capabilities = graph.toShellCapabilities())

    private val toolkitModules = listOf(
        displaySettingsModule,
        themeSettingsModule,
        privacyModule,
        aboutModule,
        advancedSettingsModule,
    )

    private val hostSettings = module {
        single<SettingsLocalDataSource> {
            object : SettingsLocalDataSource {
                override suspend fun settingsCatalog() = SettingsCatalog()
            }
        }
    }

    /**
     * What the settings repository finds with the Toolkit's modules and [hostModules] loaded after
     * them. Each Koin application is closed after use: a module's singletons outlive an
     * application that is not.
     */
    private fun searchEntries(vararg hostModules: Module): List<SettingsSearchEntry> {
        val application = koinApplication { modules(toolkitModules + settingsModule + hostSettings + hostModules) }
        return try {
            application.koin.get<SettingsRepository>().searchEntries(context = context)
        } finally {
            application.close()
        }
    }

    private fun toolkitDataSources(): List<SettingsSearchDataSource> {
        val application = koinApplication { modules(toolkitModules) }
        return try {
            application.koin.getAll<SettingsSearchDataSource>()
        } finally {
            application.close()
        }
    }

    @Test
    fun `every Toolkit settings page's results open a page toolkitGraph registers`() {
        val dataSources = toolkitDataSources()
        val entries = dataSources.flatMap { it.searchEntries(context = context) }

        assertEquals(5, dataSources.size)
        assertTrue(entries.isNotEmpty())
        assertEquals(emptyList(), entries.map { it.destination }.filterNot(graph::contains))
    }

    @Test
    fun `the settings repository searches every registered page`() {
        val toolkitEntries = toolkitDataSources().flatMap { it.searchEntries(context = context) }

        assertEquals(toolkitEntries.toSet(), searchEntries().toSet())
    }

    @Test
    fun `a host adds its own page's rows under a name of its own`() {
        val hostRow = SettingsSearchEntry(title = 1, section = 2, destination = Home)
        val host = module {
            single<SettingsSearchDataSource>(qualifier = named(name = "host")) { SettingsSearchDataSource { listOf(hostRow) } }
        }

        val entries = searchEntries(host)

        assertTrue(hostRow in entries)
        assertTrue(entries.any { it.destination == PermissionsScreen })
    }

    @Test
    fun `a host replaces a Toolkit page's rows by binding that page's name`() {
        val replacement = SettingsSearchEntry(title = 1, section = 2, destination = PrivacySettingsScreen)
        val host = module {
            single<SettingsSearchDataSource>(qualifier = named(name = "privacy")) { SettingsSearchDataSource { listOf(replacement) } }
        }

        val entries = searchEntries(host)

        assertTrue(replacement in entries)
        assertTrue(entries.none { it.destination == PermissionsScreen || it.destination == AdsSettingsScreen })
    }
}
