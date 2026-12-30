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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.InMemoryShellPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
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
 * A page's end keeps clear of the system navigation bar when scrolling has hidden the bottom bar,
 * also when the page adds the system bar itself.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class HiddenBottomBarPaddingTest {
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
    fun `content padding is the bottom bar while it shows and the system bar once it hides`() {
        show()
        dispatchInsets(navigationBar = 48)

        assertEquals("Bar shown", contentBottomPadding(), fromWindowBottom("padded"), 1f)
        assertEquals("The bar covers more than the system bar", true, contentBottomPadding() > 100f)

        hideBottomBar()

        assertEquals("Content padding", 48f, contentBottomPadding(), 0.5f)
        assertEquals("Padded page", 48f, fromWindowBottom("padded"), 1f)
        assertEquals("Page that adds the system bar itself", 48f, fromWindowBottom("padded twice"), 1f)
    }

    @Test
    fun `the end of a page stays above the keyboard after the bottom bar hides`() {
        show()
        dispatchInsets(navigationBar = 48)
        hideBottomBar()
        dispatchInsets(navigationBar = 48, keyboard = 300)

        assertEquals(300f, fromWindowBottom("padded"), 1f)
    }

    private fun hideBottomBar() {
        repeat(3) { compose.onNodeWithTag("list").performTouchInput { swipeUp(startY = centerY, endY = top + 200f) } }
        compose.waitForIdle()
        compose.onNodeWithText("Item 0").assertDoesNotExist()
    }

    private fun contentBottomPadding(): Float =
        compose.onNodeWithTag("padding").fetchSemanticsNode().config
            .first { it.key.name == "Text" }
            .value.toString().trim('[', ']').toFloat()

    private fun fromWindowBottom(tag: String): Float {
        val windowBottom = compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom
        val bottom = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.bottom
        return (windowBottom - bottom) / compose.activity.resources.displayMetrics.density
    }

    private fun dispatchInsets(navigationBar: Int, keyboard: Int = 0) {
        compose.runOnUiThread {
            val density = compose.activity.resources.displayMetrics.density
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, (navigationBar * density).toInt()))
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, (keyboard * density).toInt()))
                .build()
            ViewCompat.dispatchApplyWindowInsets(compose.activity.window.decorView, insets)
        }
        compose.waitForIdle()
    }

    private fun show() {
        val icon = IconSource.Vector(Icons.Outlined.Home)
        val graph = shellGraph(appTitle = CommonR.string.app_name) {
            tab(PaddedTabKey, NavigationR.string.updates, icon) { PaddedTab() }
            tab(EmptyTabKey, NavigationR.string.help_and_feedback, icon) { Text("Empty tab") }
        }
        compose.setContent {
            AppTheme {
                ShellHost(graph = graph, preferences = InMemoryShellPreferencesRepository(ShellSettings(hideBottomBarOnScroll = true)))
            }
        }
        compose.waitUntil(timeoutMillis = 10_000) { compose.onAllNodesWithText("Item 0").fetchSemanticsNodes().isNotEmpty() }
    }
}

@Composable
private fun PaddedTab() {
    val padding = contentPadding()
    Box(Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize().testTag("list"), contentPadding = padding) {
            items(count = 100) { index -> Text("Item $index", Modifier.padding(16.dp)) }
        }
        Text("${padding.calculateBottomPadding().value}", Modifier.testTag("padding"))
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.BottomStart) {
            Text("End", Modifier.testTag("padded"))
        }
        Box(Modifier.fillMaxSize().padding(padding).navigationBarsPadding(), contentAlignment = Alignment.BottomEnd) {
            Text("End", Modifier.testTag("padded twice"))
        }
    }
}

@Serializable
internal data object PaddedTabKey : NavKey

@Serializable
internal data object EmptyTabKey : NavKey
