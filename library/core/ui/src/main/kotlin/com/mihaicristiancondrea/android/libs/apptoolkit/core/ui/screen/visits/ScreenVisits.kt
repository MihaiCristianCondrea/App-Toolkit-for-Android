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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.visits

import androidx.lifecycle.ViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen

/** Holds one destination's [ScreenVisitTracker]s, one per screen it shows. */
internal class ScreenVisits : ViewModel() {
    private val trackers = mutableMapOf<TrackedScreen, ScreenVisitTracker>()

    fun trackerFor(screen: TrackedScreen): ScreenVisitTracker =
        trackers.getOrPut(screen) { ScreenVisitTracker(screen) }

    companion object {
        const val VIEW_MODEL_KEY: String =
            "com.mihaicristiancondrea.android.libs.apptoolkit.ScreenVisits"
    }
}
