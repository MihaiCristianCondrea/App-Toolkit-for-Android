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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.repositories

import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsText
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.data.models.ShellCapabilities
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class DefaultSettingsRepositoryTest {

    private data object Display : NavKey
    private data object Reader : NavKey

    private val catalog = SettingsCatalog(
        categories = listOf(
            SettingsCatalogCategory(
                entries = listOf(SettingsCatalogEntry(key = "display", title = SettingsText.Plain("Display"), destination = Display)),
            ),
        ),
    )

    private val display = SettingsSearchDataSource {
        listOf(
            SettingsSearchEntry(title = DARK_THEME, section = DISPLAY, destination = Display),
            SettingsSearchEntry(title = BOUNCE, section = DISPLAY, destination = Display),
        )
    }
    private val reader = SettingsSearchDataSource {
        listOf(SettingsSearchEntry(title = FONT_SIZE, section = READER, destination = Reader))
    }

    private fun capabilities(multipleTabs: Boolean) = ShellCapabilities(
        tabCount = if (multipleTabs) 3 else 1,
        startOptionCount = 1,
        declaresBanner = false,
        declaresPlayer = false,
        hasFramedPages = true,
        hasBackNavigation = true,
        layoutReachesBottomBar = true,
        layoutReachesWideNavigation = false,
        hasContentWidthLimit = false,
    )

    private fun repository(vararg sources: SettingsSearchDataSource) = DefaultSettingsRepository(
        localDataSource = object : SettingsLocalDataSource {
            override suspend fun settingsCatalog(): SettingsCatalog = catalog
        },
        searchDataSources = sources.toList(),
    )

    @Test
    fun `the root settings come from the host's local data source`() = runTest {
        assertEquals(catalog, repository().settingsCatalog())
    }

    @Test
    fun `every data source's rows are listed, in the order the sources are registered`() {
        val context = SettingsSearchContext(capabilities = capabilities(multipleTabs = true))

        assertEquals(listOf(FONT_SIZE, DARK_THEME, BOUNCE), repository(reader, display).searchEntries(context).map { it.title })
    }

    @Test
    fun `each data source lists its rows for the context it is given`() {
        val severalTabsOnly = SettingsSearchDataSource { context ->
            listOfNotNull(
                SettingsSearchEntry(title = DARK_THEME, section = DISPLAY, destination = Display)
                    .takeIf { context.capabilities.hasMultipleTabs },
                SettingsSearchEntry(title = BOUNCE, section = DISPLAY, destination = Display),
            )
        }

        val oneTab = repository(severalTabsOnly).searchEntries(SettingsSearchContext(capabilities(multipleTabs = false)))
        val tabs = repository(severalTabsOnly).searchEntries(SettingsSearchContext(capabilities(multipleTabs = true)))

        assertEquals(listOf(BOUNCE), oneTab.map { it.title })
        assertEquals(listOf(DARK_THEME, BOUNCE), tabs.map { it.title })
    }

    @Test
    fun `the same row from two data sources appears once, the first source's`() {
        val again = SettingsSearchDataSource {
            listOf(SettingsSearchEntry(title = DARK_THEME, section = READER, destination = Display))
        }

        val entries = repository(display, again).searchEntries(SettingsSearchContext(capabilities(multipleTabs = true)))

        assertEquals(listOf(DISPLAY), entries.filter { it.title == DARK_THEME }.map { it.section })
    }

    private companion object {
        const val DISPLAY = 1
        const val DARK_THEME = 2
        const val BOUNCE = 3
        const val READER = 4
        const val FONT_SIZE = 5
    }
}
