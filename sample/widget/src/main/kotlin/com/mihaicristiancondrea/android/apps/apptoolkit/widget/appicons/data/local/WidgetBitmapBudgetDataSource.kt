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

import android.content.Context
import android.os.Build
import android.view.WindowManager
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.constants.AppIconsWidgetBitmapConstants
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Estimates the platform `RemoteViews` bitmap memory cap for the current display and computes a
 * safe square pixel size for widget app icons so the full catalog stays within Android's IPC and
 * Android 17 bitmap limits.
 */
internal class WidgetBitmapBudgetDataSource(
    private val context: Context,
) {
    /**
     * Estimates the system `RemoteViews` bitmap memory ceiling (`6 * width * height` bytes) using
     * [WindowManager.getCurrentWindowMetrics] on API 30+ with a display-metrics fallback.
     */
    fun calculateWidgetMemoryCapBytes(): Long {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = context.getSystemService(WindowManager::class.java)?.currentWindowMetrics?.bounds
            if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
                return AppIconsWidgetBitmapConstants.REMOTE_VIEWS_CAP_SCREEN_MULTIPLIER *
                    bounds.width().toLong() *
                    bounds.height().toLong()
            }
        }
        val metrics = context.resources.displayMetrics
        return AppIconsWidgetBitmapConstants.REMOTE_VIEWS_CAP_SCREEN_MULTIPLIER *
            max(1, metrics.widthPixels).toLong() *
            max(1, metrics.heightPixels).toLong()
    }

    /** Returns the square pixel size to decode each icon at for a catalog of [appCount] apps. */
    fun iconSizePxFor(appCount: Int): Int = iconSizePxFor(
        appCount = appCount,
        density = context.resources.displayMetrics.density,
        memoryCapBytes = calculateWidgetMemoryCapBytes(),
    )

    internal companion object {
        /**
         * Pure calculation exposed for deterministic testing across display sizes and catalog
         * lengths.
         */
        fun iconSizePxFor(
            appCount: Int,
            density: Float,
            memoryCapBytes: Long,
        ): Int {
            val safeCount = max(1, appCount).toLong()
            val safeDensity = if (density > 0f) density else 1f
            val desiredPx = (AppIconsWidgetBitmapConstants.TARGET_ICON_SIZE_DP * safeDensity)
                .roundToInt()
                .coerceIn(
                    AppIconsWidgetBitmapConstants.PREFERRED_MIN_ICON_SIZE_PX,
                    AppIconsWidgetBitmapConstants.MAX_ICON_SIZE_PX,
                )
            val totalBudgetBytes = max(1L, memoryCapBytes / AppIconsWidgetBitmapConstants.MEMORY_BUDGET_DIVISOR)
            val perIconBudgetBytes = max(1L, totalBudgetBytes / safeCount)
            val maxSideForBudget = sqrt(
                (perIconBudgetBytes / AppIconsWidgetBitmapConstants.BYTES_PER_PIXEL_ARGB_8888).toDouble(),
            ).toInt()
            val boundedFloor = maxSideForBudget.coerceAtMost(AppIconsWidgetBitmapConstants.MIN_ICON_SIZE_PX)
            return desiredPx
                .coerceAtMost(maxSideForBudget)
                .coerceAtLeast(max(1, boundedFloor))
        }
    }
}
