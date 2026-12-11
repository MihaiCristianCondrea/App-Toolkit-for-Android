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

package com.mihaicristiancondrea.android.libs.apptoolkit.ui.navigation

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultDisplayPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultDisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.di.displaySettingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.di.privacyModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsText
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.di.settingsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.SettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.navigation.settingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.PaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.SettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ShellHost
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.InMemoryShellPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.testing.FakeAdsSettingsRepository
import io.mockk.mockk
import kotlinx.serialization.Serializable
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.robolectric.annotation.Config
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.R as DeveloperR
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.R as DisplayR
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.R as PrivacyR
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.R as SupportR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

/**
 * An app's own settings in the Toolkit's settings screen and search, declared the way a host
 * declares them: its root settings as a `SettingsLocalDataSource`, its own page's rows as a
 * `SettingsSearchDataSource` bound in Koin under a name of its own, beside the Toolkit's privacy
 * page, and its own settings screen registered with an action handler. The host page's labels
 * reuse Toolkit strings, since a library's unit tests have no resources of their own.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class HostSettingsSearchTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private var notificationActions = 0
    private lateinit var koinApplication: KoinApplication

    private val hostSearch = SettingsSearchDataSource {
        listOf(
            SettingsSearchEntry(
                title = SupportR.string.web_ad,
                section = SupportR.string.paid_support,
                destination = HostPage,
                summary = SupportR.string.summary_donations,
            ),
            SettingsSearchEntry(title = SupportR.string.non_paid_support, section = SupportR.string.paid_support, destination = HostSubpage),
            SettingsSearchEntry(title = SupportR.string.purchase_cancelled, section = SupportR.string.paid_support, destination = UnregisteredPage),
        )
    }

    private val hostGraph = hostGraph(
        onAction = { action ->
            if (action == ACTION_NOTIFICATIONS) notificationActions++
            action == ACTION_NOTIFICATIONS
        },
    )

    @Before
    fun setUp() {
        koinApplication = startKoin {
            modules(
                module {
                    single<AdsSettingsRepository> { FakeAdsSettingsRepository() }
                    single<DisplayPreferencesRepository> { DefaultDisplayPreferencesRepository(DefaultDisplayPreferencesDataSource(FakePreferencesDataStore())) }
                    single<ThemePreferencesRepository> { DefaultThemePreferencesRepository(DefaultThemePreferencesDataSource(FakePreferencesDataStore())) }
                    single<TelemetryRepository> { mockk(relaxed = true) }
                    single<SettingsLocalDataSource> { HostSettingsLocalDataSource }
                    single<SettingsSearchDataSource>(qualifier = named(name = "host")) { hostSearch }
                },
                settingsModule,
                privacyModule,
                displaySettingsModule,
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `a host page's row is found and opens the host page`() {
        openSettings()
        search("web ad")

        compose.onNodeWithText(context.getString(SupportR.string.web_ad)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Host page body").assertExists()
    }

    @Test
    fun `a host row that names its own page opens that page`() {
        openSettings()
        search("non-paid")

        compose.onNodeWithText(context.getString(SupportR.string.non_paid_support)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Host subpage body").assertExists()
    }

    @Test
    fun `search submission clears focus and keeps the query`() {
        openSettings()
        val field = compose.onNode(hasSetTextAction())
        field.performClick()
        search("web ad")
        field.assertIsFocused().performImeAction()
        field.assertIsNotFocused().assertTextEquals("web ad")
        compose.onNodeWithText(context.getString(SupportR.string.web_ad)).assertExists()
    }

    @Test
    @Config(qualifiers = "w1400dp-h900dp-mdpi")
    fun `opening a detail beside settings keeps the query without editor focus`() {
        openSettings()
        val field = compose.onNode(hasSetTextAction())
        field.performClick()
        search("web ad")
        field.assertIsFocused()
        compose.onNodeWithText(context.getString(SupportR.string.web_ad)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Host page body").assertExists()
        field.assertIsNotFocused().assertTextEquals("web ad")
    }

    @Test
    fun `host and Toolkit rows are found together`() {
        openSettings()
        search("ad")

        compose.onNodeWithText(context.getString(SupportR.string.web_ad)).assertExists()
        compose.onNodeWithText(context.getString(PrivacyR.string.ads)).assertExists()
    }

    @Test
    fun `a host row whose page is not registered is not offered`() {
        openSettings()
        search("cancelled")

        compose.onAllNodesWithText(context.getString(SupportR.string.purchase_cancelled)).assertCountEquals(0)
    }

    @Test
    fun `a root row's action still runs from search when its fallback page is not registered`() {
        openSettings()
        search("alerts")

        compose.onNodeWithText("Alerts").performClick()
        compose.waitForIdle()

        assertEquals(1, notificationActions)
        compose.onNodeWithText("Alerts").assertExists()
    }

    @Test
    fun `the host's root row shows its dynamic summary and runs its action from the list`() {
        openSettings()

        compose.onNodeWithText("2 unread").assertExists()
        compose.onNodeWithText("Alerts").performClick()
        compose.waitForIdle()

        assertEquals(1, notificationActions)
    }

    @Test
    @Config(qualifiers = "+fr-rFR")
    fun `the search reads the strings of the app's locale, ignoring accents`() {
        openSettings()
        search("publicites")

        compose.onNodeWithText(context.getString(PrivacyR.string.ads)).assertExists()
        assertEquals("Publicités", context.getString(PrivacyR.string.ads))
    }

    @Test
    fun `app B, one tab, finds the display rows its page shows and none it hides`() {
        openSettings()

        search("language")
        compose.onNodeWithText(context.getString(DisplayR.string.language)).assertExists()

        val labels = context.getString(DisplayR.string.show_labels_on_bottom_bar)
        search(labels.lowercase())
        compose.onAllNodesWithText(labels).assertCountEquals(0)
    }

    @Test
    fun `the shell overrides moved to the developer options are not searchable`() {
        openSettings()

        for (title in listOf(DeveloperR.string.shell_top_bar, DeveloperR.string.shell_hide_top_bar, DeveloperR.string.shell_back_edge)) {
            val text = context.getString(title)
            search(text.lowercase())
            compose.onAllNodesWithText(text).assertCountEquals(0)
        }
    }

    private fun openSettings() {
        compose.setContent {
            // Each test starts a new Koin instance; Compose must not reuse a closed default context.
            KoinIsolatedContext(koinApplication) {
                AppTheme {
                    ShellHost(graph = hostGraph, preferences = InMemoryShellPreferencesRepository())
                }
            }
        }
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("Open settings").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Open settings").performClick()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun search(query: String) {
        compose.onNode(hasSetTextAction()).performTextReplacement("")
        compose.onNode(hasSetTextAction()).performTextInput(query)
        compose.waitForIdle()
    }
}

private const val ACTION_NOTIFICATIONS = "notifications"

/**
 * The host's root settings: one row with a summary built from current state, whose action handles
 * the click before a page that is not registered.
 */
private object HostSettingsLocalDataSource : SettingsLocalDataSource {
    override suspend fun settingsCatalog() = SettingsCatalog(
        categories = listOf(
            SettingsCatalogCategory(
                entries = listOf(
                    SettingsCatalogEntry(
                        key = "alerts",
                        title = SettingsText.Plain(value = "Alerts"),
                        summary = SettingsText.Plain(value = "2 unread"),
                        destination = UnregisteredPage,
                        action = ACTION_NOTIFICATIONS,
                    ),
                ),
            ),
        ),
    )
}

// Navigation 3 discovers object serializers by reflection, which requires JVM-visible route classes.
@Serializable
internal data object HostHome : NavKey

@Serializable
internal data object HostPage : NavKey

@Serializable
internal data object HostSubpage : NavKey

@Serializable
internal data object UnregisteredPage : NavKey

/** The host's graph, with its own settings screen handling the root rows' actions. */
private fun hostGraph(onAction: (String) -> Boolean) = toolkitGraph(appTitle = CommonR.string.app_name) {
    settingsScreen { SettingsScreen(onAction = onAction) }
    tab(HostHome, NavigationR.string.updates, IconSource.Vector(Icons.Outlined.Home)) {
        val navigator = LocalShellNavigator.current
        Text("Open settings", Modifier.clickable { navigator.navigate(SettingsScreen) }.padding(16.dp))
    }
    page<HostPage>(paneRole = PaneRole.Detail, title = { "Host page" }) { Text("Host page body") }
    page<HostSubpage>(paneRole = PaneRole.Detail, title = { "Host subpage" }) { Text("Host subpage body") }
}
