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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import androidx.navigation3.runtime.NavKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultDisplayPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.DefaultThemePreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeAdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultDisplayPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.ThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.repositories.DefaultThemePreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.PageScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.graph.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.InMemoryShellPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.ShellSettings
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

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class TaskPageBackButtonTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val goBack: String
        get() = compose.activity.getString(CoreUiR.string.go_back)

    @Before
    fun setUp() {
        startKoin { modules(module {
                    single<AdsSettingsRepository> { FakeAdsSettingsRepository() }
                    single<DisplayPreferencesRepository> { DefaultDisplayPreferencesRepository(DefaultDisplayPreferencesDataSource(FakePreferencesDataStore())) }
                    single<ThemePreferencesRepository> { DefaultThemePreferencesRepository(DefaultThemePreferencesDataSource(FakePreferencesDataStore())) } }) }
    }

    @After
    fun tearDown() = stopKoin()

    @Test
    fun `a titled page keeps its back arrow by default with at least 48dp touch target`() {
        show(backButton = true, ownFrame = false)
        compose.onAllNodesWithContentDescription(goBack).assertCountEquals(1)
        val backNode = compose.onNodeWithContentDescription(goBack).fetchSemanticsNode()
        val minTouchPx = with(compose.density) { 48.dp.toPx() }
        assertTrue(backNode.touchBoundsInRoot.width >= minTouchPx - 0.5f)
        assertTrue(backNode.touchBoundsInRoot.height >= minTouchPx - 0.5f)
    }

    @Test
    fun `a titled task page drops the arrow and aligns its title to the leading keyline`() {
        show(backButton = false, ownFrame = false)
        val titleBounds = compose.onNodeWithText("Cleanup").getUnclippedBoundsInRoot()
        assertEquals(16f, titleBounds.left.value, 1f)
        compose.onAllNodesWithContentDescription(goBack).assertCountEquals(0)
    }

    @Test
    fun `a page drawing its own frame drops the arrow`() {
        show(backButton = false, ownFrame = true)
        compose.onNodeWithText("Cleanup").assertExists()
        compose.onAllNodesWithContentDescription(goBack).assertCountEquals(0)
    }

    private fun show(backButton: Boolean, ownFrame: Boolean) {
        val graph = shellGraph(appTitle = CommonR.string.app_name) {
            tab(TaskHome, NavigationR.string.updates, ToolkitIcon.Vector(Icons.Outlined.Home)) {
                val navigator = LocalShellNavigator.current
                LaunchedEffect(Unit) { navigator.navigate(TaskRun) }
                Text("Home")
            }
            if (ownFrame) {
                page<TaskRun> {
                    PageScaffold(title = "Cleanup", backButton = backButton) { Text("Running") }
                }
            } else {
                page<TaskRun>(title = { "Cleanup" }, backButton = backButton) { Text("Running") }
            }
        }
        compose.setContent {
            AppTheme {
                ShellHost(
                    graph = graph,
                    start = TaskHome,
                    preferences = InMemoryShellPreferencesRepository(ShellSettings()),
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Running").assertExists()
    }
}

@Serializable
internal data object TaskHome : NavKey

@Serializable
internal data object TaskRun : NavKey
