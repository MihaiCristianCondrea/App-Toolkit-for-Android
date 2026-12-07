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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import android.os.SystemClock
import android.view.View
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.VisibilityCascade

/**
 * One screen's entrance, provided by [ScreenHost]: its own cascade, so two screens never share a
 * wave, the [id] its elements save once they have played, whether the screen has [settled], the
 * [view] its window draws in, so a dialog or a sheet over it can tell it is elsewhere, and whether
 * this is the [firstInRun] copy of the screen, the one [EntranceReplay.FirstVisit] plays in. An
 * element that played before [openedAt], the entrance the screen was last opened in, plays again
 * under [EntranceReplay.OnOpen].
 */
@Stable
internal class ScreenEntrance(
    val id: Long,
    val view: View? = null,
    val firstInRun: Boolean = true,
    val openedAt: Long = id,
) {
    /**
     * Whether the screen's entrance may run: it is resumed, or, before its first resume, its
     * [EntranceCue] was reached while it was started.
     */
    var settled: Boolean by mutableStateOf(false)

    /** Whether the screen has been resumed in this entrance, after which only resuming settles it. */
    var resumed: Boolean = false

    val cascade: VisibilityCascade = VisibilityCascade()

    /** When content in the screen last scrolled, on [SystemClock.uptimeMillis]; read on the main thread. */
    private var scrolledAt: Long = NEVER_SCROLLED

    /**
     * Notes every scroll inside the screen, a person's drag or the fling after it. [ScreenHost]
     * installs it around the screen's content, so any list in it reports here.
     */
    val scrollWatcher: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            scrolledAt = SystemClock.uptimeMillis()
            return Offset.Zero
        }
    }

    /**
     * Whether the screen's content is scrolling now. An element that arrives meanwhile was
     * brought in by the scroll, not by the screen opening, so it enters at once, outside the
     * cascade.
     */
    fun isScrolling(now: Long = SystemClock.uptimeMillis()): Boolean =
        scrolledAt != NEVER_SCROLLED && now - scrolledAt <= SCROLL_QUIET_MILLIS

    private companion object {
        const val NEVER_SCROLLED: Long = Long.MIN_VALUE

        /** How long after the last scroll step the content still counts as scrolling. */
        const val SCROLL_QUIET_MILLIS: Long = 150L
    }
}
