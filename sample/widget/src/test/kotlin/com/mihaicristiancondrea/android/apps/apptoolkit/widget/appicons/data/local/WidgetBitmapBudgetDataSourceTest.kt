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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.local

import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.constants.AppIconsWidgetBitmapConstants
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WidgetBitmapBudgetDataSourceTest {

    @Test
    fun `small catalogs use the capped high-density icon resolution within the memory budget`() {
        val capBytes = 1080L * 2400L * AppIconsWidgetBitmapConstants.REMOTE_VIEWS_CAP_SCREEN_MULTIPLIER

        val sizePx = WidgetBitmapBudgetDataSource.iconSizePxFor(
            appCount = 12,
            density = 3f,
            memoryCapBytes = capBytes,
        )

        assertEquals(AppIconsWidgetBitmapConstants.MAX_ICON_SIZE_PX, sizePx)
    }

    @Test
    fun `large catalogs scale down icon dimensions so total bitmap memory stays within the safe budget`() {
        val capBytes = 480L * 800L * AppIconsWidgetBitmapConstants.REMOTE_VIEWS_CAP_SCREEN_MULTIPLIER
        val safeBudget = capBytes / AppIconsWidgetBitmapConstants.MEMORY_BUDGET_DIVISOR
        val appCount = 60

        val sizePx = WidgetBitmapBudgetDataSource.iconSizePxFor(
            appCount = appCount,
            density = 3f,
            memoryCapBytes = capBytes,
        )
        val estimatedTotalBytes = appCount.toLong() *
            sizePx *
            sizePx *
            AppIconsWidgetBitmapConstants.BYTES_PER_PIXEL_ARGB_8888

        assertTrue(sizePx < AppIconsWidgetBitmapConstants.MAX_ICON_SIZE_PX)
        assertTrue(sizePx >= AppIconsWidgetBitmapConstants.MIN_ICON_SIZE_PX)
        assertTrue(estimatedTotalBytes <= safeBudget)
    }

    @Test
    fun `very large catalogs shrink further when required to stay below the memory cap`() {
        val capBytes = 320L * 480L * AppIconsWidgetBitmapConstants.REMOTE_VIEWS_CAP_SCREEN_MULTIPLIER
        val safeBudget = capBytes / AppIconsWidgetBitmapConstants.MEMORY_BUDGET_DIVISOR
        val appCount = 120

        val sizePx = WidgetBitmapBudgetDataSource.iconSizePxFor(
            appCount = appCount,
            density = 2f,
            memoryCapBytes = capBytes,
        )
        val estimatedTotalBytes = appCount.toLong() *
            sizePx *
            sizePx *
            AppIconsWidgetBitmapConstants.BYTES_PER_PIXEL_ARGB_8888

        assertTrue(sizePx >= 1)
        assertTrue(estimatedTotalBytes <= safeBudget)
    }
}
