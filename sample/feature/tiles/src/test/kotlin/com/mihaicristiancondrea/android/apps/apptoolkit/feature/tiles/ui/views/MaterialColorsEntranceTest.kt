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

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import io.mockk.mockk
import org.junit.After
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
import org.robolectric.annotation.GraphicsMode

/**
 * The entrance of the Material Colors tool, seen as whether the list still changes after a frame:
 * the swatches it opens with enter, and the ones a scroll brings in are already in place.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h480dp-xhdpi")
class MaterialColorsEntranceTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val list: SemanticsNodeInteraction get() = compose.onNodeWithTag("material_colors_list")

    private val firstStrip: SemanticsNodeInteraction
        get() = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange)).onFirst()

    @Before
    fun setUp() {
        startKoin { modules(module { single<ClipboardRepository> { mockk(relaxed = true) } }) }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalTelemetry provides FakeTelemetryRepository()) {
                    MaterialColorsToolContent(
                        selected = SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S50),
                        onAddWidget = null,
                    )
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    private fun picture(): Bitmap = list.captureToImage().asAndroidBitmap()

    private fun settle() = compose.mainClock.advanceTimeBy(3_000)

    /** Whether the list looks the same now as it does once every animation has ended. */
    private fun isInPlace(): Boolean {
        val now = picture()
        settle()
        return now.sameAs(picture())
    }

    /** Drags without letting go, so no fling follows. */
    private fun SemanticsNodeInteraction.drag(step: Offset) {
        performTouchInput {
            down(center)
            repeat(times = 5) { moveBy(step) }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    @Test
    fun `the colours it opens with enter`() {
        assertFalse(isInPlace())
    }

    @Test
    fun `a colour scrolled in along its row is in place`() {
        settle()
        val opened = picture()

        firstStrip.drag(step = Offset(x = -80f, y = 0f))

        assertFalse("The row did not scroll", opened.sameAs(picture()))
        assertTrue(isInPlace())
    }

    @Test
    fun `a row scrolled in with the list is in place`() {
        settle()
        val opened = picture()

        list.drag(step = Offset(x = 0f, y = -120f))

        assertFalse("The list did not scroll", opened.sameAs(picture()))
        assertTrue(isInPlace())
    }
}
