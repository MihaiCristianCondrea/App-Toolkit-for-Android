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

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilitiesUiModel
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import android.content.res.Resources
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsText
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.mappers.toSearchRows
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.mappers.toSettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchEnvironment
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.mappers.toSettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreferenceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsSearchIndexTest {

    private data object Home : NavKey
    private data object Display : NavKey
    private data object Reader : NavKey
    private data object ReaderTheme : NavKey
    private data object Missing : NavKey

    private val graph: ShellGraph = shellGraph(appTitle = 0) {
        tab(Home, 0, IconSource.Vector(Icons.Outlined.Home)) {}
        page<Display> {}
        page<Reader> {}
        page<ReaderTheme> {}
    }

    private val french = mapOf(
        DISPLAY to "Display",
        DARK_THEME to "Dark theme",
        BOUNCE to "Bounce buttons",
        BOUNCE_SUMMARY to "Buttons spring back when pressed",
        READER to "Lecteur",
        FONT_SIZE to "Taille de police",
        FONT_SIZE_SUMMARY to "Plus grand ou plus petit",
        READER_THEME to "Thème de lecture",
        ORPHAN to "Orphan row",
        NOTIFICATIONS to "Notifications",
    )

    private val displayEntries = listOf(
        SettingsSearchEntry(title = DARK_THEME, section = DISPLAY, destination = Display),
        SettingsSearchEntry(title = BOUNCE, section = DISPLAY, destination = Display, summary = BOUNCE_SUMMARY),
    )

    private val readerEntries = listOf(
        SettingsSearchEntry(title = FONT_SIZE, section = READER, destination = Reader, summary = FONT_SIZE_SUMMARY),
        SettingsSearchEntry(title = READER_THEME, section = READER, destination = ReaderTheme),
    )

    private val rootCatalog = SettingsCatalog(
        categories = listOf(
            SettingsCatalogCategory(
                entries = listOf(
                    SettingsCatalogEntry(
                        key = "notifications",
                        title = SettingsText.Resource(id = NOTIFICATIONS),
                        summary = SettingsText.Plain(value = "Alerts and sounds"),
                        destination = Display,
                    ),
                    SettingsCatalogEntry(
                        key = "about",
                        title = SettingsText.Plain(value = "About"),
                        summary = SettingsText.Plain(value = "Version and licences"),
                        destination = Reader,
                    ),
                ),
            ),
        ),
    )

    private fun resources(strings: Map<Int, String> = french): Resources = mockk {
        every { getString(any()) } answers { strings[firstArg()] ?: throw IllegalArgumentException("No string ${firstArg<Int>()}") }
    }

    private fun environment(strings: Map<Int, String> = french) = SettingsSearchEnvironment(
        capabilities = graph.toShellCapabilities().toShellCapabilitiesUiModel(),
        isRegistered = graph::contains,
        resources = resources(strings),
    )

    private fun index(
        catalog: SettingsCatalog = rootCatalog,
        entries: List<SettingsSearchEntry> = displayEntries + readerEntries,
        environment: SettingsSearchEnvironment = environment(),
        onUnregistered: (NavKey, String?, Boolean) -> Unit = { _, _, _ -> },
    ) = SettingsSearchIndex {
        catalog.toSearchRows(environment = environment, onUnregistered = onUnregistered) +
            entries.toSearchRows(environment = environment, onUnregistered = onUnregistered)
    }

    /** The rows each result draws, reusing the root rows the settings screen draws. */
    private fun SettingsSearchIndex.rows(
        query: String,
        catalog: SettingsCatalog = rootCatalog,
        onAction: (String) -> Boolean = { false },
    ): List<SettingsPreference> {
        val root = catalog.toSettingsConfig(resources = resources(), styles = Styles, onAction = onAction)
            .categories.flatMap { it.preferences }.associateBy { it.key.orEmpty() }
        return matching(query).mapNotNull { it.toSettingsPreference(rootPreferences = root) }
    }

    private fun SettingsSearchIndex.titles(query: String): List<String?> = rows(query).map { it.title }

    @Test
    fun `the host's own rows are found by title and summary`() {
        assertEquals(listOf("Notifications"), index().titles("notif"))
        assertEquals(listOf("About"), index().titles("licences"))
    }

    @Test
    fun `a root result draws the settings screen's own row, with its style`() {
        val row = index().rows("notif").single()

        assertEquals(Styles.getValue("notifications").icon, row.icon)
        assertTrue(row.useIconContainer)
        assertEquals("Alerts and sounds", row.summary)
        assertEquals(Display, row.destination)
    }

    @Test
    fun `a page's rows are found by title, summary and section`() {
        assertEquals(listOf("Taille de police"), index().titles("taille"))
        assertEquals(listOf("Taille de police"), index().titles("petit"))
        assertEquals(listOf("Taille de police", "Thème de lecture"), index().titles("lecteur"))
    }

    @Test
    fun `every word must match, in any order`() {
        assertEquals(listOf("Bounce buttons"), index().titles("display bounce"))
        assertEquals(listOf("Bounce buttons"), index().titles("  BOUNCE   display "))
        assertEquals(listOf("Bounce buttons"), index().titles("display\tbounce\n"))
        assertEquals(emptyList(), index().titles("display lecteur"))
    }

    @Test
    fun `case and accents are ignored`() {
        assertEquals(listOf("Thème de lecture"), index().titles("THEME DE"))
        assertEquals(listOf("Dark theme", "Thème de lecture"), index().titles("thème"))
    }

    @Test
    fun `uppercase I matches lowercase i regardless of default locale`() {
        val previousLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertEquals(listOf("Bounce buttons"), index().titles("DISPLAY BOUNCE"))
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    @Test
    fun `a blank query finds nothing`() {
        assertEquals(emptyList(), index().titles("   "))
    }

    @Test
    fun `a page result opens its page, or the page its row names, and shows its page`() {
        val rows = index().rows("lecteur")

        assertEquals(listOf<NavKey?>(Reader, ReaderTheme), rows.map { it.destination })
        assertTrue(rows.all { it.summary == "Lecteur" })
    }

    @Test
    fun `root rows come first, then the pages' rows in the order given`() {
        val readerFirst = index(entries = readerEntries + displayEntries).titles("e")

        assertEquals(listOf("Taille de police", "Thème de lecture", "Dark theme", "Bounce buttons"), readerFirst.takeLast(4))
        assertEquals("Notifications", readerFirst.first())
    }

    @Test
    fun `a page's row whose destination is not registered is left out and reported`() {
        val reported = mutableListOf<Triple<NavKey, String?, Boolean>>()
        val orphan = listOf(SettingsSearchEntry(title = ORPHAN, section = DISPLAY, destination = Missing))

        val results = index(entries = orphan, onUnregistered = { key, title, kept -> reported += Triple(key, title, kept) })
            .titles("orphan")

        assertEquals(emptyList(), results)
        assertEquals(listOf(Triple<NavKey, String?, Boolean>(Missing, "Orphan row", false)), reported)
    }

    @Test
    fun `a root row that only opens an unregistered page is left out`() {
        val catalog = catalogOf(SettingsCatalogEntry(key = "orphan", title = SettingsText.Plain("Orphan"), destination = Missing))
        val reported = mutableListOf<Boolean>()

        val results = index(catalog = catalog, onUnregistered = { _, _, kept -> reported += kept }).matching("orphan")

        assertEquals(emptyList(), results)
        assertEquals(listOf(false), reported)
    }

    @Test
    fun `a root row with an action keeps it, without an unregistered fallback`() {
        val catalog = catalogOf(
            SettingsCatalogEntry(key = "alerts", title = SettingsText.Plain("Alerts"), destination = Missing, action = "open_alerts"),
        )
        val reported = mutableListOf<Boolean>()
        val actions = mutableListOf<String>()

        val index = index(catalog = catalog, onUnregistered = { _, _, kept -> reported += kept })
        val row = index.rows(query = "alerts", catalog = catalog, onAction = { actions += it; true }).single()

        assertEquals(SettingsSearchResult.Root(key = "alerts", destination = null), index.matching("alerts").single())
        assertNull(row.destination)
        assertEquals(true, row.action?.invoke())
        assertEquals(listOf("open_alerts"), actions)
        assertEquals(listOf(true), reported)
    }

    @Test
    fun `a root row with an action and a registered fallback keeps both`() {
        val catalog = catalogOf(
            SettingsCatalogEntry(key = "alerts", title = SettingsText.Plain("Alerts"), destination = Display, action = "open_alerts"),
        )

        val row = index(catalog = catalog).rows(query = "alerts", catalog = catalog).single()

        assertEquals(Display, row.destination)
        assertEquals(false, row.action?.invoke())
    }

    @Test
    fun `a root row without a destination stays searchable`() {
        val catalog = catalogOf(SettingsCatalogEntry(key = "rate", title = SettingsText.Plain("Rate the app"), action = "rate"))

        assertEquals(SettingsSearchResult.Root(key = "rate", destination = null), index(catalog = catalog).matching("rate").single())
    }

    @Test
    fun `a summary that cannot be resolved is not searched, and the row still is`() {
        val broken = listOf(SettingsSearchEntry(title = DARK_THEME, section = DISPLAY, destination = Display, summary = MISSING_STRING))

        assertEquals(listOf("Dark theme"), index(entries = broken).titles("dark"))
    }

    @Test
    fun `the text follows the resources it is built with, as after a locale change`() {
        val english = mapOf(
            READER to "Reader",
            FONT_SIZE to "Font size",
            FONT_SIZE_SUMMARY to "Larger or smaller",
            READER_THEME to "Reading theme",
        )

        val rebuilt = index(catalog = SettingsCatalog(), entries = readerEntries, environment = environment(english))

        assertEquals(listOf("Font size"), rebuilt.matching("font").map { (it as SettingsSearchResult.Page).title })
        assertEquals(emptyList(), rebuilt.matching("taille"))
    }

    @Test
    fun `rows are built on the first search only`() {
        var built = 0
        val environment = environment()
        val index = SettingsSearchIndex {
            built++
            displayEntries.toSearchRows(environment = environment)
        }

        assertEquals(0, built)
        index.matching("dark")
        index.matching("bounce")
        assertEquals(1, built)
    }

    private fun catalogOf(vararg entries: SettingsCatalogEntry) =
        SettingsCatalog(categories = listOf(SettingsCatalogCategory(entries = entries.toList())))

    private companion object {
        const val DISPLAY = 1
        const val DARK_THEME = 2
        const val BOUNCE = 3
        const val BOUNCE_SUMMARY = 4
        const val READER = 5
        const val FONT_SIZE = 6
        const val FONT_SIZE_SUMMARY = 7
        const val READER_THEME = 8
        const val ORPHAN = 9
        const val NOTIFICATIONS = 10
        const val MISSING_STRING = 99

        val Styles = mapOf(
            "notifications" to SettingsPreferenceStyle(icon = IconSource.Vector(Icons.Outlined.Home), useIconContainer = true),
        )
    }
}
