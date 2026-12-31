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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance

import android.os.SystemClock
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ScreenEntranceConstants

/**
 * Notes every scroll inside the content it is installed around, a person's drag or the fling after
 * it, so an element that arrives can tell whether a scroll brought it in. Used on the main thread.
 */
internal class ScrollWatcher : NestedScrollConnection {

    /** When the content last scrolled, on [SystemClock.uptimeMillis]. */
    private var scrolledAt: Long = ScreenEntranceConstants.NEVER_SCROLLED

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        scrolledAt = SystemClock.uptimeMillis()
        return Offset.Zero
    }

    fun isScrolling(now: Long = SystemClock.uptimeMillis()): Boolean =
        scrolledAt != ScreenEntranceConstants.NEVER_SCROLLED && now - scrolledAt <= ScreenEntranceConstants.SCROLL_QUIET_MILLIS
}
