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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultDisplayPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultDisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.InMemoryShellPreferencesRepository
import kotlinx.serialization.Serializable
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.annotation.Config
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

/**
 * The shell lays its content out once. Inside a lookahead scope, which a shared transition opens,
 * Compose lays it out twice, and the extra pass can crash a lazy list with "measure is called on a
 * deactivated node".
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class ContentLayoutPassTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val lookaheadPasses = mutableSetOf<String>()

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
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun `a tab and a page are laid out once on an upright phone`() = assertLaidOutOnce()

    @Test
    @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun `a tab and a page are laid out once beside the rail`() = assertLaidOutOnce()

    @Test
    fun `the check notices a lookahead scope`() {
        compose.setContent { LookaheadScope { Box(Modifier.recordsLookahead("scope")) } }
        compose.waitForIdle()

        assertEquals(setOf("scope"), lookaheadPasses)
    }

    private fun assertLaidOutOnce() {
        val graph = shellGraph(appTitle = CommonR.string.app_name) {
            tab(LayoutPassHome, NavigationR.string.updates, IconSource.Vector(Icons.Outlined.Home)) {
                val navigator = LocalShellNavigator.current
                Text("Open page", Modifier.padding(contentPadding()).padding(24.dp).recordsLookahead("tab").clickable { navigator.navigate(LayoutPassPage) })
            }
            page<LayoutPassPage>(title = { "Page" }) { Text("Page content", Modifier.recordsLookahead("page")) }
        }
        compose.setContent { AppTheme { ShellHost(graph = graph, preferences = InMemoryShellPreferencesRepository()) } }
        compose.onNodeWithText("Open page").performClick()
        compose.onNodeWithText("Page content").assertExists()

        assertEquals(emptySet<String>(), lookaheadPasses)
    }

    private fun Modifier.recordsLookahead(name: String) = layout { measurable, constraints ->
        if (isLookingAhead) lookaheadPasses += name
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
}

@Serializable
internal data object LayoutPassHome : NavKey

@Serializable
internal data object LayoutPassPage : NavKey
