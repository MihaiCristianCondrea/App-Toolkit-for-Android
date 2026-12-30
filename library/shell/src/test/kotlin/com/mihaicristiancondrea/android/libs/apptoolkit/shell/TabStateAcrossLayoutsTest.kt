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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.InMemoryShellPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import org.junit.After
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
 * A tab keeps what it holds, such as an open sheet or a scroll position, when the window turns or
 * folds and the navigation moves from under it to beside it, or the other way round.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class TabStateAcrossLayoutsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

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
    fun `a recreated tab restores its state beside every kind of navigation`() {
        var mode = ShellLayoutMode.BottomBar
        val restoration = StateRestorationTester(compose)
        restoration.setContent { AppTheme { ShellHost(graph = graph(), preferences = remember { preferences(mode) }) } }
        compose.onNodeWithTag("add").performClick()

        listOf(ShellLayoutMode.Rail, ShellLayoutMode.PermanentDrawer, ShellLayoutMode.BottomBar).forEach { next ->
            mode = next
            restoration.emulateSavedInstanceStateRestore()
            compose.waitForIdle()
            compose.onNodeWithText("Saved 1", substring = true).assertExists()
        }
    }

    @Test
    fun `a tab stays composed when the navigation moves without a new activity`() {
        val preferences = preferences(ShellLayoutMode.BottomBar)
        compose.setContent { AppTheme { ShellHost(graph = graph(), preferences = preferences) } }
        compose.onNodeWithTag("add").performClick()

        listOf(ShellLayoutMode.ExpandedRail, ShellLayoutMode.BottomBar).forEach { next ->
            runBlocking { preferences.update { it.copy(layoutMode = next) } }
            compose.waitForIdle()
            compose.onNodeWithText("Saved 1, kept 1").assertExists()
        }
    }

    private fun preferences(mode: ShellLayoutMode) = InMemoryShellPreferencesRepository(ShellSettings(layoutMode = mode))

    private fun graph() = shellGraph(appTitle = CommonR.string.app_name) {
        tab(LayoutsHomeKey, NavigationR.string.updates, IconSource.Vector(Icons.Outlined.Home)) {
            var saved by rememberSaveable { mutableIntStateOf(0) }
            var kept by remember { mutableIntStateOf(0) }
            TextButton(
                onClick = {
                    saved++
                    kept++
                },
                modifier = Modifier.testTag("add"),
            ) {
                Text("Saved $saved, kept $kept")
            }
        }
    }
}

@Serializable
internal data object LayoutsHomeKey : NavKey
