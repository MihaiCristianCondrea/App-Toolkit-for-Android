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
package com.mihaicristiancondrea.android.libs.apptoolkit.shell

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultDisplayPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultDisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.InMemoryShellPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import kotlinx.serialization.Serializable
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.annotation.Config

/** Pages opened over the shell, on a phone held upright and beside the rail when it is turned. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w891dp-h411dp-land-xhdpi")
class PagesBesideNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val goBack: String
        get() = compose.activity.getString(CoreUiR.string.go_back)

    @Before
    fun setUp() {
        startKoin {
            modules(
                module {
                    single<DisplayPreferencesRepository> {
                        DefaultDisplayPreferencesRepository(DefaultDisplayPreferencesDataSource(FakePreferencesDataStore()))
                    }
                    single<ThemePreferencesRepository> {
                        DefaultThemePreferencesRepository(DefaultThemePreferencesDataSource(FakePreferencesDataStore()))
                    }
                },
            )
        }
    }

    @After
    fun tearDown() = stopKoin()

    @Test
    fun `a page the rail lists looks the same opened from a page as from the rail`() {
        show()
        railItem(NavigationR.string.settings).performClick()
        compose.onNodeWithText("Get help").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Help content").assertExists()
        compose.onAllNodesWithContentDescription(goBack).assertCountEquals(0)
        railItem(NavigationR.string.help_and_feedback).assertIsSelected()
        railItem(NavigationR.string.settings).assertIsNotSelected()
    }

    @Test
    @Config(qualifiers = "w891dp-h200dp-land-xhdpi")
    fun `the rail scrolls to the entry whose page opened`() {
        show()
        railItem(NavigationR.string.settings).performScrollTo().performClick()
        val help = railItem(NavigationR.string.help_and_feedback)
        help.assertIsNotDisplayed()

        compose.onNodeWithText("Get help").performClick()
        compose.waitForIdle()

        help.assertIsDisplayed()
    }

    @Test
    fun `back from a listed page returns to the page that opened it`() {
        show()
        railItem(NavigationR.string.settings).performClick()
        compose.onNodeWithText("Get help").performClick()
        compose.waitForIdle()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        compose.onNodeWithText("Get help").assertExists()
        railItem(NavigationR.string.settings).assertIsSelected()
    }

    @Test
    fun `any other page keeps its back arrow and leaves its opener marked`() {
        show()
        railItem(NavigationR.string.settings).performClick()
        compose.onNodeWithText("Licenses").performClick()
        compose.waitForIdle()

        compose.onNodeWithContentDescription(goBack).assertExists()
        railItem(NavigationR.string.settings).assertIsSelected()
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun `upright, a listed page opened from a page keeps its back arrow`() {
        show()
        compose.onNodeWithText("Open settings").performClick()
        compose.onNodeWithText("Get help").performClick()
        compose.waitForIdle()

        compose.onNodeWithContentDescription(goBack).assertExists()
    }

    @Test
    fun `the back gesture leaves the page underneath where it is`() {
        show()
        railItem(NavigationR.string.settings).performClick()
        compose.waitForIdle()
        val resting = compose.onNodeWithText("Get help").fetchSemanticsNode().boundsInRoot
        compose.onNodeWithText("Licenses").performClick()
        compose.waitForIdle()

        holdBackGesture()

        assertEquals(resting, compose.onNodeWithText("Get help").fetchSemanticsNode().boundsInRoot)
        assertTrue(compose.onNodeWithText("Licenses content").fetchSemanticsNode().boundsInRoot.left > resting.left)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun `the system's layer under its buttons stays off while the bottom bar shows`() {
        val window = compose.activity.window
        window.isNavigationBarContrastEnforced = true
        show()
        assertFalse(window.isNavigationBarContrastEnforced)

        compose.onNodeWithText("Open settings").performClick()
        compose.waitForIdle()
        assertTrue(window.isNavigationBarContrastEnforced)
    }

    @Test
    fun `the system's layer under its buttons stays on beside the rail`() {
        val window = compose.activity.window
        window.isNavigationBarContrastEnforced = true
        show()
        assertTrue(window.isNavigationBarContrastEnforced)
    }

    private fun railItem(label: Int) = compose.onNode(isSelectable() and hasText(compose.activity.getString(label)))

    /** Holds a back swipe from the left edge halfway. */
    private fun holdBackGesture() {
        val gesture = DirectNavigationEventInput()
        compose.runOnUiThread {
            compose.activity.navigationEventDispatcher.addInput(gesture)
            gesture.backStarted(NavigationEvent(touchX = 0f, touchY = 400f, progress = 0f, swipeEdge = NavigationEvent.EDGE_LEFT))
            gesture.backProgressed(NavigationEvent(touchX = 300f, touchY = 400f, progress = 0.5f, swipeEdge = NavigationEvent.EDGE_LEFT))
        }
        compose.waitForIdle()
    }

    private fun show() {
        val graph = shellGraph(appTitle = CommonR.string.app_name) {
            tab(BesideHome, NavigationR.string.updates, IconSource.Vector(Icons.Outlined.Home)) {
                val navigator = LocalShellNavigator.current
                Text("Open settings", Modifier.clickable { navigator.navigate(BesideSettings) })
            }
            page<BesideSettings>(title = { "Settings page" }) {
                val navigator = LocalShellNavigator.current
                Column(Modifier.padding(24.dp)) {
                    Text("Get help", Modifier.clickable { navigator.navigate(BesideHelp) })
                    Text("Licenses", Modifier.clickable { navigator.navigate(BesideLicenses) })
                }
            }
            page<BesideHelp>(title = { "Help page" }) { Text("Help content") }
            page<BesideLicenses>(title = { "Licenses page" }) { Text("Licenses content") }
            drawer {
                link(BesideSettings, NavigationR.string.settings, IconSource.Vector(Icons.Outlined.Home))
                link(BesideHelp, NavigationR.string.help_and_feedback, IconSource.Vector(Icons.Outlined.Home))
            }
        }
        compose.setContent {
            AppTheme { ShellHost(graph = graph, preferences = InMemoryShellPreferencesRepository(ShellSettings())) }
        }
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("Open settings").fetchSemanticsNodes().isNotEmpty()
        }
    }
}

@Serializable
internal data object BesideHome : NavKey

@Serializable
internal data object BesideSettings : NavKey

@Serializable
internal data object BesideHelp : NavKey

@Serializable
internal data object BesideLicenses : NavKey
