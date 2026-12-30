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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class AnimatedIconButtonDirectionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun neighbourLeft(): Float = compose.onNodeWithTag("neighbour").fetchSemanticsNode().boundsInRoot.left

    @Test
    fun `the button beside one that leaves glides over instead of jumping`() {
        var visible by mutableStateOf(true)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MaterialTheme {
                Row {
                    AnimatedIconButtonDirection(
                        visible = visible,
                        icon = IconSource.Vector(Icons.Rounded.Search),
                        contentDescription = "Search",
                        onClick = {},
                    )
                    Box(Modifier.testTag("neighbour").size(48.dp))
                }
            }
        }
        compose.mainClock.advanceTimeBy(2_000)
        val start = neighbourLeft()
        assertTrue("The button took no room: $start", start > 0f)

        visible = false
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeBy(120)
        val midway = neighbourLeft()
        assertTrue("The neighbour jumped or stood still: $start -> $midway", midway > 0f && midway < start)

        compose.mainClock.advanceTimeBy(2_000)
        assertEquals(0f, neighbourLeft())
    }

    @Test
    fun `tonal top bar button renders 40dp visually, keeps 48dp touch target and layout slot, and invokes click`() {
        var clicks = 0
        compose.setContent {
            MaterialTheme {
                Row {
                    AnimatedIconButtonDirection(
                        icon = IconSource.Vector(Icons.AutoMirrored.Rounded.ArrowBack),
                        contentDescription = "Go back",
                        onClick = { clicks++ },
                        style = GeneralButtonStyle.Tonal,
                    )
                    Box(Modifier.testTag("neighbour").size(48.dp))
                }
            }
        }
        compose.waitForIdle()

        val button = compose.onNodeWithContentDescription("Go back")
        button.assertSmallTopBarMetrics()
        val minTouchPx = with(compose.density) { 48.dp.toPx() }
        assertTrue("Expected layout slot >= 48dp, neighbour started at ${neighbourLeft()}px", neighbourLeft() >= minTouchPx - 0.5f)
        button.performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun `switching between tonal drawer menu and tonal back crossfades in place without shifting`() {
        var isBack by mutableStateOf(false)
        var clicks = 0
        compose.setContent {
            MaterialTheme {
                AnimatedIconButtonDirection(
                    icon = IconSource.Vector(if (isBack) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Menu),
                    contentDescription = if (isBack) "Go back" else "Open menu",
                    onClick = { clicks++ },
                    style = GeneralButtonStyle.Tonal,
                )
            }
        }
        compose.waitForIdle()
        val menuBounds = compose.onNodeWithContentDescription("Open menu")
            .assertSmallTopBarMetrics()
            .getUnclippedBoundsInRoot()
        compose.onNodeWithContentDescription("Open menu").performClick()
        assertEquals(1, clicks)

        isBack = true
        compose.waitForIdle()
        val backBounds = compose.onNodeWithContentDescription("Go back")
            .assertSmallTopBarMetrics()
            .getUnclippedBoundsInRoot()
        assertEquals(menuBounds.left.value, backBounds.left.value, 0.5f)
        assertEquals(menuBounds.top.value, backBounds.top.value, 0.5f)
        compose.onNodeWithContentDescription("Go back").performClick()
        assertEquals(2, clicks)
    }

    @Test
    fun `explicit style overrides keep native 40dp visual bounds and 48dp touch target`() {
        var clicks = 0
        compose.setContent {
            MaterialTheme {
                Row {
                    AnimatedIconButtonDirection(
                        icon = IconSource.Vector(Icons.Rounded.Search),
                        contentDescription = "Text action",
                        onClick = { clicks++ },
                        style = GeneralButtonStyle.Text,
                    )
                    AnimatedIconButtonDirection(
                        icon = IconSource.Vector(Icons.Rounded.Menu),
                        contentDescription = "Outlined action",
                        onClick = { clicks++ },
                        style = GeneralButtonStyle.Outlined,
                    )
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithContentDescription("Text action")
            .assertSmallTopBarMetrics()
            .performClick()
        compose.onNodeWithContentDescription("Outlined action")
            .assertSmallTopBarMetrics()
            .performClick()
        assertEquals(2, clicks)
    }

    @Test
    fun `tonal button inside top app bar tints icon with onSecondaryContainer`() {
        val scheme = lightColorScheme(
            secondaryContainer = Color(0xFF102030),
            onSecondaryContainer = Color(0xFFE03040),
            onSurface = Color(0xFF00AA00),
            onSurfaceVariant = Color(0xFF0000AA),
        )
        compose.setContent {
            MaterialTheme(colorScheme = scheme) {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        AnimatedIconButtonDirection(
                            icon = IconSource.Vector(solidSquareIcon()),
                            contentDescription = "Back",
                            onClick = {},
                            style = GeneralButtonStyle.Tonal,
                        )
                    },
                )
            }
        }
        compose.waitForIdle()

        val pixels = compose.onNodeWithContentDescription("Back").captureToImage().toPixelMap()
        val center = pixels[pixels.width / 2, pixels.height / 2]
        assertColorEquals(expected = scheme.onSecondaryContainer, actual = center)
    }

    @Test
    fun `containerColor override without contentColor derives matching theme content color`() {
        val scheme = lightColorScheme(
            secondaryContainer = Color(0xFF102030),
            onSecondaryContainer = Color(0xFFE03040),
            surfaceContainerHighest = Color(0xFF203040),
            onSurface = Color(0xFF11CC22),
        )
        compose.setContent {
            MaterialTheme(colorScheme = scheme) {
                GeneralButton(
                    icon = IconSource.Vector(solidSquareIcon()),
                    contentDescription = "Neutral tonal",
                    onClick = {},
                    style = GeneralButtonStyle.Tonal,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                )
            }
        }
        compose.waitForIdle()

        val pixels = compose.onNodeWithContentDescription("Neutral tonal").captureToImage().toPixelMap()
        val center = pixels[pixels.width / 2, pixels.height / 2]
        assertColorEquals(expected = scheme.onSurface, actual = center)
    }

    private fun solidSquareIcon(): ImageVector = ImageVector.Builder(
        name = "SolidSquare",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(0f, 0f)
            lineTo(24f, 0f)
            lineTo(24f, 24f)
            lineTo(0f, 24f)
            close()
        }
    }.build()

    private fun assertColorEquals(expected: Color, actual: Color) {
        assertEquals("red", expected.red, actual.red, 0.02f)
        assertEquals("green", expected.green, actual.green, 0.02f)
        assertEquals("blue", expected.blue, actual.blue, 0.02f)
    }

    private fun SemanticsNodeInteraction.assertSmallTopBarMetrics(): SemanticsNodeInteraction {
        val touchBounds = fetchSemanticsNode().touchBoundsInRoot
        val minTouchPx = with(compose.density) { 48.dp.toPx() }
        assertTrue("Expected touch width >= 48dp, actual ${touchBounds.width}px", touchBounds.width >= minTouchPx - 0.5f)
        assertTrue("Expected touch height >= 48dp, actual ${touchBounds.height}px", touchBounds.height >= minTouchPx - 0.5f)
        val visualBounds = getUnclippedBoundsInRoot()
        assertEquals(40f, (visualBounds.right - visualBounds.left).value, 1f)
        assertEquals(40f, (visualBounds.bottom - visualBounds.top).value, 1f)
        return this
    }
}
