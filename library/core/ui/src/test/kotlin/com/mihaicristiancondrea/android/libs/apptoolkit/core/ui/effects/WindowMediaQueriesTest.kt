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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.LocalUiMediaScope
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.window.core.layout.WindowSizeClass
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.window.AppWindowWidthSizeClass
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@OptIn(ExperimentalMediaQueryApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class WindowMediaQueriesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `rememberWindowWidthSizeClass tracks breakpoints and skips same-bucket recompositions`() {
        val mediaScope = FakeUiMediaScope(width = 400.dp, height = 800.dp)
        var recompositions = 0

        compose.setContent {
            CompositionLocalProvider(LocalUiMediaScope provides mediaScope) {
                val widthClass = rememberWindowWidthSizeClass()
                recompositions += 1
                Text(text = widthClass.name)
            }
        }

        compose.waitForIdle()
        compose.onNodeWithText(AppWindowWidthSizeClass.Compact.name).assertExists()
        assertEquals(1, recompositions)

        // Resizing within Compact must not recompose readers thanks to derivedMediaQuery.
        mediaScope.widthState = 480.dp
        compose.waitForIdle()
        mediaScope.widthState = 599.dp
        compose.waitForIdle()
        assertEquals(1, recompositions)

        mediaScope.widthState = 600.dp
        compose.waitForIdle()
        compose.onNodeWithText(AppWindowWidthSizeClass.Medium.name).assertExists()
        assertEquals(2, recompositions)

        mediaScope.widthState = 840.dp
        compose.waitForIdle()
        compose.onNodeWithText(AppWindowWidthSizeClass.Expanded.name).assertExists()
        assertEquals(3, recompositions)

        mediaScope.widthState = 1200.dp
        compose.waitForIdle()
        compose.onNodeWithText(AppWindowWidthSizeClass.Large.name).assertExists()
        assertEquals(4, recompositions)

        mediaScope.widthState = 1600.dp
        compose.waitForIdle()
        compose.onNodeWithText(AppWindowWidthSizeClass.ExtraLarge.name).assertExists()
        assertEquals(5, recompositions)
    }

    @Test
    fun `rememberWindowSizeClass derives V2 width and height breakpoints from LocalUiMediaScope`() {
        val mediaScope = FakeUiMediaScope(width = 412.dp, height = 915.dp)
        var captured: WindowSizeClass? = null

        compose.setContent {
            CompositionLocalProvider(LocalUiMediaScope provides mediaScope) {
                captured = rememberWindowSizeClass()
            }
        }

        compose.waitForIdle()
        assertEquals(0, captured?.minWidthDp)
        assertEquals(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND, captured?.minHeightDp)

        mediaScope.widthState = 1280.dp
        mediaScope.heightState = 600.dp
        compose.waitForIdle()
        assertEquals(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND, captured?.minWidthDp)
        assertEquals(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND, captured?.minHeightDp)
    }

    private class FakeUiMediaScope(
        width: Dp,
        height: Dp,
    ) : UiMediaScope {
        var widthState: Dp by mutableStateOf(width)
        var heightState: Dp by mutableStateOf(height)

        override val windowPosture: UiMediaScope.WindowPosture = UiMediaScope.WindowPosture(emptyList())
        override val windowWidth: Dp get() = widthState
        override val windowHeight: Dp get() = heightState
        override val pointerPrecision: UiMediaScope.PointerPrecision = UiMediaScope.PointerPrecision.Coarse
        override val keyboardKind: UiMediaScope.KeyboardKind = UiMediaScope.KeyboardKind.Virtual
        override val hasMicrophone: Boolean = true
        override val hasCamera: Boolean = true
        override val viewingDistance: UiMediaScope.ViewingDistance = UiMediaScope.ViewingDistance.Near
    }
}
