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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell

import androidx.activity.ComponentActivity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.TopBarSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ShellSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The bar is a different Material composable per style. Its buttons must survive a swap between
 * them, or a tab switch replays their entrance: the menu button and actions slid out and back in.
 */
@OptIn(ExperimentalMaterial3Api::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ShellTopAppBarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `the menu button and actions keep their state when the bar changes style`() {
        var style by mutableStateOf(TopBarStyle.Small)
        var navigationCompositions = 0
        var actionCompositions = 0
        compose.setContent {
            MaterialTheme {
                ShellTopAppBar(
                    style = style,
                    title = "Title",
                    navigationIcon = { DisposableEffect(Unit) { navigationCompositions++; onDispose {} } },
                    actions = { DisposableEffect(Unit) { actionCompositions++; onDispose {} } },
                    scrollBehavior = null,
                )
            }
        }
        compose.waitForIdle()

        style = TopBarStyle.CenterAligned
        compose.waitForIdle()
        style = TopBarStyle.Large
        compose.waitForIdle()

        assertEquals(1, navigationCompositions)
        assertEquals(1, actionCompositions)
    }

    @Test
    fun `search edits and programmatic updates use the same query`() {
        val search = ShellSearch(initialQuery = "initial")
        compose.setContent {
            MaterialTheme {
                TopBarSearchField(TopBarSearch(state = search, hint = "Search"))
            }
        }

        val field = compose.onNode(hasSetTextAction())
        field.assertTextEquals("initial")
        field.performTextReplacement("typed")
        compose.runOnIdle {
            assertEquals("typed", search.query)
            search.query = "updated"
        }
        field.assertTextEquals("updated")

        compose.onNodeWithContentDescription(compose.activity.getString(R.string.clear_search))
            .performClick()
        compose.runOnIdle { assertEquals("", search.query) }
    }

    @Test
    fun `search tab changes retain queries without transferring editor focus`() {
        val first = ShellSearch(initialQuery = "first")
        val second = ShellSearch(initialQuery = "second")
        var current by mutableStateOf(first)
        compose.setContent {
            MaterialTheme {
                ShellTopAppBar(
                    style = TopBarStyle.Small,
                    title = "Tools",
                    navigationIcon = {},
                    actions = {},
                    scrollBehavior = null,
                    search = TopBarSearch(state = current, hint = "Search"),
                )
            }
        }

        val field = compose.onNode(hasSetTextAction())
        field.performClick().assertIsFocused()
        field.performTextReplacement("first edited")
        compose.runOnIdle { current = second }
        field.assertTextEquals("second").assertIsNotFocused()

        field.performClick().assertIsFocused()
        compose.runOnIdle { current = first }
        field.assertTextEquals("first edited").assertIsNotFocused()
        compose.runOnIdle { assertEquals("second", second.query) }
    }

    @Test
    fun `search submission clears focus without clearing the query`() {
        val search = ShellSearch(initialQuery = "query")
        compose.setContent {
            MaterialTheme {
                TopBarSearchField(TopBarSearch(state = search, hint = "Search"))
            }
        }

        val field = compose.onNode(hasSetTextAction())
        field.performClick().assertIsFocused()
        field.performImeAction()
        field.assertIsNotFocused().assertTextEquals("query")
    }

    @Test
    fun `large title wraps past compact slot height without clipping`() {
        val longTitle = "Display & accessibility settings"
        compose.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.6f),
            ) {
                MaterialTheme {
                    ShellTopAppBar(
                        style = TopBarStyle.Large,
                        title = longTitle,
                        navigationIcon = {},
                        actions = {},
                        scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(),
                    )
                }
            }
        }
        compose.waitForIdle()

        val bounds = compose.onNodeWithText(longTitle).getUnclippedBoundsInRoot()
        assertTrue(
            "Expected expanded large title to exceed 48dp compact height, was ${bounds.height}",
            bounds.height > 48.dp,
        )
    }

    @Test
    fun `large collapsed style collapses once measured`() {
        var collapsedFraction = 0f
        compose.setContent {
            MaterialTheme {
                val behavior = rememberTopBarScrollBehavior(TopBarStyle.LargeCollapsed)
                collapsedFraction = behavior.state.collapsedFraction
                ShellTopAppBar(
                    style = TopBarStyle.LargeCollapsed,
                    title = "Settings",
                    navigationIcon = {},
                    actions = {},
                    scrollBehavior = behavior,
                )
            }
        }
        compose.waitForIdle()

        assertTrue("Expected LargeCollapsed bar to start collapsed, fraction=$collapsedFraction", collapsedFraction > 0.9f)
        compose.onNodeWithText("Settings").assertExists()
    }

    @Test
    fun `swapping search off on a center aligned bar restores the title without rebuilding navigation`() {
        val searchState = ShellSearch(initialQuery = "query")
        var showSearch by mutableStateOf(true)
        var navCompositions = 0
        compose.setContent {
            MaterialTheme {
                ShellTopAppBar(
                    style = TopBarStyle.CenterAligned,
                    title = "Dashboard",
                    navigationIcon = { DisposableEffect(Unit) { navCompositions++; onDispose {} } },
                    actions = {},
                    scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState()),
                    search = if (showSearch) TopBarSearch(state = searchState, hint = "Search") else null,
                )
            }
        }
        compose.waitForIdle()
        compose.onNode(hasSetTextAction()).assertTextEquals("query")

        showSearch = false
        compose.waitForIdle()

        compose.onNodeWithText("Dashboard").assertExists()
        assertEquals(1, navCompositions)
    }
}
