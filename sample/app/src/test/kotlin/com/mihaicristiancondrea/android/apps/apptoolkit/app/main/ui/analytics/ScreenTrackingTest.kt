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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.analytics

import com.mihaicristiancondrea.android.apps.apptoolkit.core.analytics.models.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.analytics.ARTICLE_DEMO_SCREEN
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.analytics.COMPONENTS_SCREEN
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.NUMBERS_SCREEN
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.PLAY_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.models.TrackedScreen
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The app is the one module that sees every feature, so it checks their screens together. */
class ScreenTrackingTest {

    private val screens = listOf(
        MAIN_SCREEN,
        AppScreenTracking.Screens.TOOLKIT_TILES,
        NUMBERS_SCREEN,
        PLAY_SCREEN,
        COMPONENTS_SCREEN,
        ARTICLE_DEMO_SCREEN,
    )

    @Test
    fun `screen names and classes are unique and nonblank`() {
        val names = screens.map(TrackedScreen::name)
        val classes = screens.map(TrackedScreen::className)

        assertEquals(names.size, names.toSet().size)
        assertEquals(classes.size, classes.toSet().size)
        assertTrue(names.none(String::isBlank))
        assertTrue(classes.none { it.isNullOrBlank() })
    }

    @Test
    fun `screen identities keep their reported values`() {
        assertEquals(
            listOf(
                "Main" to "MainScreen",
                "ToolkitTiles" to "ToolkitTilesScreen",
                "Numbers" to "NumbersScreen",
                "Play" to "PlayScreen",
                "Components" to "ComponentsScreen",
                "ArticleDemo" to "ArticleDemoScreen",
            ),
            screens.map { it.name to it.className },
        )
    }
}
