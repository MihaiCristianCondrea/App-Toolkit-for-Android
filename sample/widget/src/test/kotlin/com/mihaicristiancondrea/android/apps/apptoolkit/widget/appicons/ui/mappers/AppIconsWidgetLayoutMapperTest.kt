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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.mappers

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.shouldRefreshCatalog
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.views.components.stablePositiveItemId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AppIconsWidgetLayoutMapperTest {

    @Test
    fun `2 by 2 layout uses two columns without app names or header title`() {
        val spec = AppIconsWidgetDefaults.SIZE_2X2.toAppIconsWidgetLayoutSpec()

        assertEquals(2, spec.columns)
        assertFalse(spec.showAppNames)
        assertFalse(spec.showHeaderTitle)
        assertTrue(spec.iconOnlyTileHeight >= 48.dp)
    }

    @Test
    fun `3 by 2 layout uses three columns with icons only and visible header title`() {
        val spec = AppIconsWidgetDefaults.SIZE_3X2.toAppIconsWidgetLayoutSpec()

        assertEquals(3, spec.columns)
        assertFalse(spec.showAppNames)
        assertTrue(spec.showHeaderTitle)
        assertTrue(spec.iconOnlyTileHeight >= 48.dp)
    }

    @Test
    fun `3 by 3 layout uses three columns with app names`() {
        val spec = AppIconsWidgetDefaults.SIZE_3X3.toAppIconsWidgetLayoutSpec()

        assertEquals(3, spec.columns)
        assertTrue(spec.showAppNames)
        assertTrue(spec.showHeaderTitle)
        assertTrue(spec.showStateIcon)
    }

    @Test
    fun `4 by 2 layout uses four compact columns without app names`() {
        val spec = AppIconsWidgetDefaults.SIZE_4X2.toAppIconsWidgetLayoutSpec()

        assertEquals(4, spec.columns)
        assertFalse(spec.showAppNames)
        assertTrue(spec.showHeaderTitle)
        assertEquals(AppIconsWidgetDefaults.ICON_SIZE_COMPACT, spec.iconSize)
        assertTrue(spec.iconOnlyTileHeight >= 48.dp)
    }

    @Test
    fun `4 by 4 and wider layouts expand to four and five columns with app names`() {
        val spec4x4 = AppIconsWidgetDefaults.SIZE_4X4.toAppIconsWidgetLayoutSpec()
        val spec5x4 = AppIconsWidgetDefaults.SIZE_5X4.toAppIconsWidgetLayoutSpec()

        assertEquals(4, spec4x4.columns)
        assertTrue(spec4x4.showAppNames)
        assertEquals(AppIconsWidgetDefaults.ICON_SIZE_EXPANDED, spec4x4.iconSize)

        assertEquals(5, spec5x4.columns)
        assertTrue(spec5x4.showAppNames)
        assertEquals(AppIconsWidgetDefaults.ICON_SIZE_STANDARD, spec5x4.iconSize)
    }

    @Test
    fun `resize with a fresh cached catalog skips redundant network fetches`() {
        val now = 1_000_000L

        assertFalse(
            shouldRefreshCatalog(
                hasSavedCatalog = true,
                refreshToken = 2L,
                lastFetchedToken = 2L,
                lastFetchAtMs = now - 30_000L,
                nowMs = now,
            ),
        )
    }

    @Test
    fun `explicit refresh token increment triggers a fetch independently per widget instance`() {
        val now = 1_000_000L

        assertTrue(
            shouldRefreshCatalog(
                hasSavedCatalog = true,
                refreshToken = 3L,
                lastFetchedToken = 2L,
                lastFetchAtMs = now - 5_000L,
                nowMs = now,
            ),
        )
        assertFalse(
            shouldRefreshCatalog(
                hasSavedCatalog = true,
                refreshToken = 0L,
                lastFetchedToken = 0L,
                lastFetchAtMs = now - 5_000L,
                nowMs = now,
            ),
        )
    }

    @Test
    fun `missing cache or expired freshness window triggers a catalog fetch`() {
        val now = 2_000_000L

        assertTrue(
            shouldRefreshCatalog(
                hasSavedCatalog = false,
                refreshToken = 0L,
                lastFetchedToken = 0L,
                lastFetchAtMs = now - 1_000L,
                nowMs = now,
            ),
        )
        assertTrue(
            shouldRefreshCatalog(
                hasSavedCatalog = true,
                refreshToken = 0L,
                lastFetchedToken = 0L,
                lastFetchAtMs = now - AppIconsWidgetDefaults.AUTO_REFRESH_INTERVAL_MS - 1L,
                nowMs = now,
            ),
        )
    }

    @Test
    fun `stable grid item IDs are strictly positive and distinct across catalog entries`() {
        val packages = List(25) { index -> "com.example.catalog.app$index" }
        val ids = packages.map { it.stablePositiveItemId() }

        assertTrue(ids.all { it > 0L })
        assertEquals(packages.size, ids.toSet().size)
        assertEquals(packages.first().stablePositiveItemId(), packages.first().stablePositiveItemId())
    }

    @Test
    fun `tight breakpoints keep two columns below 205dp and never squish icons horizontally`() {
        val pixelTwoByTwo = DpSize(width = 195.dp, height = 226.dp)
        val compactTwoByTwoSpec = pixelTwoByTwo.toAppIconsWidgetLayoutSpec()
        assertEquals(2, compactTwoByTwoSpec.columns)
        assertFalse(compactTwoByTwoSpec.showAppNames)

        val narrowThreeByThree = DpSize(width = 205.dp, height = 205.dp)
        val narrowThreeByThreeSpec = narrowThreeByThree.toAppIconsWidgetLayoutSpec()
        assertEquals(3, narrowThreeByThreeSpec.columns)
        assertTrue(narrowThreeByThreeSpec.showAppNames)
        val availableInnerWidth =
            ((narrowThreeByThree.width - narrowThreeByThreeSpec.horizontalPadding * 2) / narrowThreeByThreeSpec.columns) -
                (narrowThreeByThreeSpec.cellHalfSpacing * 2) -
                (AppIconsWidgetDefaults.LABELED_TILE_HORIZONTAL_PADDING * 2)
        assertTrue(narrowThreeByThreeSpec.iconSize <= availableInnerWidth)
    }
}
