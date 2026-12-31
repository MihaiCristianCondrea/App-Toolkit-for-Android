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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

/** The Material Colors tool as a Paint Chips chip opens it, and its add-widget action. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [31])
class MaterialColorsToolContentTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUpKoin() {
        startKoin { modules(module { single<ClipboardRepository> { mockk(relaxed = true) } }) }
    }

    @After
    fun tearDownKoin() {
        stopKoin()
    }

    private fun show(selected: SystemColor?, onAddWidget: (() -> Boolean)?) {
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalTelemetry provides FakeTelemetryRepository()) {
                    MaterialColorsToolContent(selected = selected, onAddWidget = onAddWidget)
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `the chip's colour is scrolled to and the only one marked`() {
        show(selected = SystemColor(palette = SystemPalette.ACCENT2, shade = SystemShade.S700), onAddWidget = null)

        val marked = compose.onAllNodes(isSelected()).fetchSemanticsNodes()
        assertEquals(1, marked.size)
        assertEquals(1, compose.onAllNodes(isSelected() and hasText("700", substring = true, ignoreCase = true)).fetchSemanticsNodes().size)
        compose.onNodeWithText(context.getString(R.string.tool_material_colors_android_accent_2)).assertExists()
    }

    @Test
    fun `without a chip nothing is marked`() {
        show(selected = null, onAddWidget = null)

        assertTrue(compose.onAllNodes(isSelected()).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `the add-widget action asks the launcher and only shows when it can be asked`() {
        var requests = 0
        show(selected = null, onAddWidget = { requests++; true })

        compose.onNodeWithText(context.getString(R.string.tool_material_colors_add_widget)).performClick()

        assertEquals(1, requests)
        assertEquals(null, ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun `a launcher that refuses the widget is explained`() {
        show(selected = null, onAddWidget = { false })

        compose.onNodeWithText(context.getString(R.string.tool_material_colors_add_widget)).performClick()

        assertEquals(context.getString(R.string.tool_material_colors_add_widget_failed), ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun `no action is offered where the launcher cannot be asked`() {
        show(selected = null, onAddWidget = null)

        compose.onNodeWithText(context.getString(R.string.tool_material_colors_add_widget)).assertDoesNotExist()
    }

    @Test
    fun `changing the selected colour scrolls to the new palette and moves the mark`() {
        val selected = mutableStateOf<SystemColor?>(
            SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S200),
        )
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalTelemetry provides FakeTelemetryRepository()) {
                    MaterialColorsToolContent(selected = selected.value, onAddWidget = null)
                }
            }
        }
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodes(isSelected() and hasText("200", substring = true, ignoreCase = true)).fetchSemanticsNodes().size)

        compose.runOnIdle {
            selected.value = SystemColor(palette = SystemPalette.NEUTRAL1, shade = SystemShade.S800)
        }
        compose.waitForIdle()

        assertEquals(1, compose.onAllNodes(isSelected()).fetchSemanticsNodes().size)
        assertEquals(1, compose.onAllNodes(isSelected() and hasText("800", substring = true, ignoreCase = true)).fetchSemanticsNodes().size)
        compose.onNodeWithText(context.getString(R.string.tool_material_colors_android_neutral_1)).assertExists()
    }
}
