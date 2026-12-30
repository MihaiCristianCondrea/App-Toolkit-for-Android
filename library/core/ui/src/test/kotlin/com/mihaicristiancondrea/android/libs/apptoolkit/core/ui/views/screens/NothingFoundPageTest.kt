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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.screens

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.suggestions.Suggestion
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.suggestions.SuggestionGroup
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [36], qualifiers = "w360dp-h800dp")
class NothingFoundPageTest {

    @get:Rule
    val compose = createComposeRule()

    private var opened: String? = null

    @Test
    fun `clearing the search is offered only without suggestions`() {
        show(persistentListOf(group("Try searching for")))

        compose.onNodeWithText("Nothing found").assertIsDisplayed()
        compose.onNodeWithText("Show all").assertExists()
        compose.onNodeWithText("Clear search").assertExists()
        compose.onNodeWithText("Try searching for").assertDoesNotExist()
    }

    @Test
    fun `suggestions share a row of two and answer a tap`() {
        show(persistentListOf(group("Try searching for", "Photos", "Contacts", "Cache")))

        compose.onNodeWithText("Clear search").assertDoesNotExist()
        compose.onNodeWithText("Cache").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("Cache", opened) }
        val [photos, contacts, cache] = positions("Photos", "Contacts", "Cache")
        assertEquals(photos.y, contacts.y)
        assertTrue(photos.x < contacts.x)
        assertTrue(cache.y > photos.y)
    }

    @Test
    fun `large text puts each suggestion in a row of its own`() {
        show(persistentListOf(group("Try searching for", "Photos", "Contacts")), fontScale = 2f)

        compose.onNodeWithText("Contacts").performScrollTo()
        val [photos, contacts] = positions("Photos", "Contacts")
        assertTrue(contacts.y > photos.y)
    }

    @Test
    fun `the page is in the middle and its ad ends it`() {
        show(persistentListOf(group("Try searching for", "Photos")), hasAction = false) {
            Box(Modifier.size(80.dp).testTag("ad"))
        }

        val window = compose.onRoot().getBoundsInRoot()
        val picture = compose.onNodeWithTag("picture", useUnmergedTree = true).getBoundsInRoot()
        val ad = compose.onNodeWithTag("ad", useUnmergedTree = true).getBoundsInRoot()
        assertEquals(picture.top.value, (window.bottom - ad.bottom).value, 1f)
        assertTrue(ad.top > compose.onNodeWithText("Photos").getBoundsInRoot().bottom)
    }

    @Test
    fun `an ad that draws nothing leaves the suggestions in the middle`() {
        show(persistentListOf(group("Try searching for", "Photos")), hasAction = false) {}

        val window = compose.onRoot().getBoundsInRoot()
        val picture = compose.onNodeWithTag("picture", useUnmergedTree = true).getBoundsInRoot()
        val tile = compose.onNodeWithText("Photos").getBoundsInRoot()
        assertEquals(picture.top.value, (window.bottom - tile.bottom).value, 1f)
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp")
    fun `a wide window keeps the page narrow and in the middle`() {
        show(persistentListOf(group("Try searching for", "Photos")))

        val window = compose.onRoot().getBoundsInRoot()
        val tile = compose.onNodeWithText("Photos").getBoundsInRoot()
        assertEquals(420f, tile.width.value, 1f)
        assertEquals(tile.left.value, (window.right - tile.right).value, 1f)
    }

    private fun group(title: String, vararg labels: String) = SuggestionGroup(
        title = title,
        suggestions = labels.map { label -> Suggestion(label = label, mark = {}, onClick = { opened = label }) }.toImmutableList(),
    )

    private fun positions(vararg labels: String) =
        labels.map { label -> compose.onNodeWithText(label).fetchSemanticsNode().positionInRoot }

    private fun show(
        suggestions: ImmutableList<SuggestionGroup>,
        fontScale: Float = 1f,
        hasAction: Boolean = true,
        ad: (@Composable () -> Unit)? = null,
    ) {
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    NothingFoundPage(
                        message = "No tool matches",
                        illustration = { entrance -> Box(entrance.size(80.dp).testTag("picture")) },
                        suggestions = suggestions,
                        ad = ad,
                        onClearSearch = {},
                        action = if (hasAction) ({ Text("Show all") }) else null,
                    )
                }
            }
        }
    }
}
