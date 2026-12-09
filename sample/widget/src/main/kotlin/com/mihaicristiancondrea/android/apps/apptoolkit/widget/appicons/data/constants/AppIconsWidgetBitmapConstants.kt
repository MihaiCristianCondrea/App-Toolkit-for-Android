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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.constants

/**
 * Platform bitmap memory and concurrency bounds for the App Icons widget.
 *
 * Android's `system_server` caps `RemoteViews` bitmap memory at `6 * width * height` bytes
 * (1.5x an ARGB_8888 screen buffer). All grid icons are bundled into one `RemoteCollectionItems`
 * transaction, so the widget scales icon bitmaps to stay well under that ceiling and bounds
 * parallel icon loading.
 */
internal object AppIconsWidgetBitmapConstants {
    /** System `RemoteViews` bitmap cap multiplier (`1.5 * 4` bytes per display pixel). */
    const val REMOTE_VIEWS_CAP_SCREEN_MULTIPLIER: Long = 6L

    /** Keep widget icon bitmaps within half the estimated cap to absorb display changes and chrome. */
    const val MEMORY_BUDGET_DIVISOR: Long = 2L

    /** App icons preserve rounded transparency and therefore decode as 4-byte `ARGB_8888`. */
    const val BYTES_PER_PIXEL_ARGB_8888: Long = 4L

    /** Visual target icon size in dp before pixel clamping. */
    const val TARGET_ICON_SIZE_DP: Int = 44

    /** Preferred lower pixel bound when the catalog comfortably fits the memory cap. */
    const val PREFERRED_MIN_ICON_SIZE_PX: Int = 48

    /** Upper pixel bound per icon so bitmaps stay sharp without bloating IPC payloads. */
    const val MAX_ICON_SIZE_PX: Int = 96

    /** Minimum icon dimension used when a very large catalog requires aggressive downsampling. */
    const val MIN_ICON_SIZE_PX: Int = 16

    /** Maximum number of icons loaded concurrently from PackageManager or Coil. */
    const val MAX_CONCURRENT_ICON_LOADS: Int = 4
}
