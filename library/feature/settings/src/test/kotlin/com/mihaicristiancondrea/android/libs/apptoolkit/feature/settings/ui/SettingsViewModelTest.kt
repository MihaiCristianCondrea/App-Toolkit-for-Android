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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilitiesUiModel
import android.content.res.Resources
import androidx.lifecycle.SavedStateHandle
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.UiText
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsText
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.repositories.SettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.contracts.SettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchEnvironment
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.data.models.ShellCapabilities
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()

        private const val DARK_THEME = 1
        private const val DISPLAY = 2
    }

    private data object Display : NavKey
    private data object Missing : NavKey

    private val telemetryRepository = FakeTelemetryRepository()

    private val filled = catalogOf(SettingsCatalogEntry(key = "display", title = SettingsText.Plain("Display"), destination = Display))
    private val empty = SettingsCatalog(categories = emptyList())

    private fun catalogOf(vararg entries: SettingsCatalogEntry) =
        SettingsCatalog(categories = listOf(SettingsCatalogCategory(entries = entries.toList())))

    private fun environment(
        strings: Map<Int, String> = mapOf(DARK_THEME to "Dark theme", DISPLAY to "Display"),
        tabs: Int = 3,
    ) = SettingsSearchEnvironment(
        capabilities = ShellCapabilities(
            tabCount = tabs,
            startOptionCount = tabs,
            declaresBanner = false,
            declaresPlayer = false,
            hasFramedPages = true,
            hasBackNavigation = true,
            layoutReachesBottomBar = true,
            layoutReachesWideNavigation = false,
            hasContentWidthLimit = false,
        ).toShellCapabilitiesUiModel(),
        isRegistered = { it != Missing },
        resources = mockk<Resources> { every { getString(any()) } answers { strings.getValue(firstArg()) } },
    )

    private fun createViewModel(
        repository: FakeSettingsRepository,
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        onUnregistered: (NavKey, String?, Boolean) -> Unit = { _, _, _ -> },
    ): SettingsViewModel = SettingsViewModel(
        settingsRepository = repository,
        telemetryRepository = telemetryRepository,
        savedStateHandle = savedStateHandle,
        onUnregisteredSearchResult = onUnregistered,
    )

    private fun advance() = dispatcherExtension.testDispatcher.scheduler.advanceUntilIdle()

    private fun SettingsViewModel.loadAndSearch(query: String, environment: SettingsSearchEnvironment = environment()) {
        onEvent(event = SettingsEvent.Load)
        onEvent(event = SettingsEvent.SetSearchEnvironment(environment = environment))
        advance()
        onEvent(event = SettingsEvent.SetQuery(query = query))
    }

    @Test
    fun `nothing loads before the list asks`() {
        val repository = FakeSettingsRepository(filled)
        val viewModel = createViewModel(repository)
        advance()

        assertEquals(Loadable.Loading, viewModel.state.value.catalog)
        assertEquals(0, repository.catalogCalls)
    }

    @Test
    fun `loading shows the host's catalog`() = runTest(dispatcherExtension.testDispatcher) {
        val viewModel = createViewModel(FakeSettingsRepository(filled))

        viewModel.onEvent(event = SettingsEvent.Load)
        advance()

        assertEquals(Loadable.Ready(value = filled), viewModel.state.value.catalog)
    }

    @Test
    fun `a catalog with no category shows the empty state with its message`() =
        runTest(dispatcherExtension.testDispatcher) {
            val viewModel = createViewModel(FakeSettingsRepository(empty))

            viewModel.onEvent(event = SettingsEvent.Load)
            advance()

            val catalog = assertIs<Loadable.Empty>(viewModel.state.value.catalog)
            assertEquals(R.string.error_no_settings_found, (catalog.message as UiText.StringResource).resourceId)
        }

    @Test
    fun `a catalog whose categories have no rows shows the empty state`() =
        runTest(dispatcherExtension.testDispatcher) {
            val emptyCategories = SettingsCatalog(
                categories = listOf(SettingsCatalogCategory(title = SettingsText.Plain("General"), entries = emptyList())),
            )
            val viewModel = createViewModel(FakeSettingsRepository(emptyCategories))

            viewModel.onEvent(event = SettingsEvent.Load)
            advance()

            assertIs<Loadable.Empty>(viewModel.state.value.catalog)
        }

    @Test
    fun `a data source that throws shows a failure and reports it`() = runTest(dispatcherExtension.testDispatcher) {
        val viewModel = createViewModel(FakeSettingsRepository(filled, failure = IllegalStateException("bug")))

        viewModel.onEvent(event = SettingsEvent.Load)
        advance()

        assertIs<Loadable.Failed>(viewModel.state.value.catalog)
        assertTrue(telemetryRepository.loggedEvents.any { it.name == "vm_op_error" })
    }

    @Test
    fun `loading again replaces the empty state`() = runTest(dispatcherExtension.testDispatcher) {
        val repository = FakeSettingsRepository(empty)
        val viewModel = createViewModel(repository)
        viewModel.onEvent(event = SettingsEvent.Load)
        advance()
        assertIs<Loadable.Empty>(viewModel.state.value.catalog)

        repository.catalog = filled
        viewModel.onEvent(event = SettingsEvent.Load)
        advance()

        assertEquals(Loadable.Ready(value = filled), viewModel.state.value.catalog)
    }

    @Test
    fun `reloading while already ready refreshes in place without flashing loading`() =
        runTest(dispatcherExtension.testDispatcher) {
            val updated = catalogOf(
                SettingsCatalogEntry(
                    key = "display",
                    title = SettingsText.Plain("Display"),
                    summary = SettingsText.Plain("Dark"),
                    destination = Display,
                ),
            )
            val repository = FakeSettingsRepository(filled)
            val viewModel = createViewModel(repository)
            viewModel.onEvent(event = SettingsEvent.Load)
            advance()

            val statesAfterInitialLoad = mutableListOf<Loadable<SettingsCatalog>>()
            val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect { statesAfterInitialLoad += it.catalog }
            }

            repository.catalog = updated
            viewModel.onEvent(event = SettingsEvent.Load)
            advance()
            collector.cancel()

            assertFalse(statesAfterInitialLoad.any { it is Loadable.Loading })
            assertEquals(Loadable.Ready(value = updated), viewModel.state.value.catalog)
        }

    @Test
    fun `a query finds root rows and the pages' rows`() {
        val viewModel = createViewModel(FakeSettingsRepository(filled))

        viewModel.loadAndSearch(query = "display")

        assertEquals(
            listOf(
                SettingsSearchResult.Root(key = "display", destination = Display),
                SettingsSearchResult.Page(key = "search_Display_1", title = "Dark theme", section = "Display", destination = Display),
            ),
            viewModel.state.value.results,
        )
    }

    @Test
    fun `a blank query shows no results`() {
        val viewModel = createViewModel(FakeSettingsRepository(filled))

        viewModel.loadAndSearch(query = "   ")

        assertNull(viewModel.state.value.results)
        assertEquals("   ", viewModel.state.value.query)
    }

    @Test
    fun `the search index is built on the first real search only`() {
        val repository = FakeSettingsRepository(filled)
        val viewModel = createViewModel(repository)

        viewModel.loadAndSearch(query = "")
        assertEquals(0, repository.searchCalls)

        viewModel.onEvent(event = SettingsEvent.SetQuery(query = "dark"))
        viewModel.onEvent(event = SettingsEvent.SetQuery(query = "display"))
        assertEquals(1, repository.searchCalls)
    }

    @Test
    fun `nothing is searched before the screen sends its environment`() {
        val repository = FakeSettingsRepository(filled)
        val viewModel = createViewModel(repository)
        viewModel.onEvent(event = SettingsEvent.Load)
        advance()

        viewModel.onEvent(event = SettingsEvent.SetQuery(query = "dark"))
        assertNull(viewModel.state.value.results)

        viewModel.onEvent(event = SettingsEvent.SetSearchEnvironment(environment = environment()))
        assertEquals(listOf("Dark theme"), viewModel.pageTitles())
    }

    @Test
    fun `a new environment rebuilds the results, as after a locale change`() {
        val repository = FakeSettingsRepository(filled)
        val viewModel = createViewModel(repository)
        viewModel.loadAndSearch(query = "th")
        assertEquals(listOf("Dark theme"), viewModel.pageTitles())

        viewModel.onEvent(
            event = SettingsEvent.SetSearchEnvironment(
                environment = environment(strings = mapOf(DARK_THEME to "Thème sombre", DISPLAY to "Affichage")),
            ),
        )

        assertEquals(listOf("Thème sombre"), viewModel.pageTitles())
        assertEquals(2, repository.searchCalls)
    }

    @Test
    fun `the data sources list their rows for the screen's capabilities`() {
        val repository = FakeSettingsRepository(filled)
        val viewModel = createViewModel(repository)

        viewModel.loadAndSearch(query = "dark", environment = environment(tabs = 1))

        assertEquals(1, repository.lastContext?.capabilities?.tabCount)
    }

    @Test
    fun `a result whose page is not registered is left out and reported`() {
        val repository = FakeSettingsRepository(
            catalog = filled,
            entries = listOf(SettingsSearchEntry(title = DARK_THEME, section = DISPLAY, destination = Missing)),
        )
        val reported = mutableListOf<NavKey>()
        val viewModel = createViewModel(repository, onUnregistered = { key, _, _ -> reported += key })

        viewModel.loadAndSearch(query = "dark")

        assertEquals(emptyList(), viewModel.state.value.results)
        assertEquals(listOf<NavKey>(Missing), reported)
    }

    @Test
    fun `the query is kept in the saved state and restored`() {
        val savedStateHandle = SavedStateHandle()
        createViewModel(FakeSettingsRepository(filled), savedStateHandle).loadAndSearch(query = "dark")

        val restored = createViewModel(FakeSettingsRepository(filled), savedStateHandle)
        restored.onEvent(event = SettingsEvent.Load)
        restored.onEvent(event = SettingsEvent.SetSearchEnvironment(environment = environment()))
        advance()

        assertEquals("dark", restored.state.value.query)
        assertEquals(listOf("Dark theme"), restored.pageTitles())
    }

    @Test
    fun `clearing the query shows the categories again`() {
        val viewModel = createViewModel(FakeSettingsRepository(filled))
        viewModel.loadAndSearch(query = "dark")

        viewModel.onEvent(event = SettingsEvent.SetQuery(query = ""))

        assertNull(viewModel.state.value.results)
    }

    private fun SettingsViewModel.pageTitles(): List<String>? =
        state.value.results?.filterIsInstance<SettingsSearchResult.Page>()?.map { it.title }

    private class FakeSettingsRepository(
        var catalog: SettingsCatalog,
        private val failure: Throwable? = null,
        private val entries: List<SettingsSearchEntry> = listOf(
            SettingsSearchEntry(title = DARK_THEME, section = DISPLAY, destination = Display),
        ),
    ) : SettingsRepository {
        var catalogCalls: Int = 0
            private set
        var searchCalls: Int = 0
            private set
        var lastContext: SettingsSearchContext? = null
            private set

        override suspend fun settingsCatalog(): SettingsCatalog {
            catalogCalls++
            failure?.let { throw it }
            return catalog
        }

        override fun searchEntries(context: SettingsSearchContext): List<SettingsSearchEntry> {
            searchCalls++
            lastContext = context
            return entries
        }
    }
}
