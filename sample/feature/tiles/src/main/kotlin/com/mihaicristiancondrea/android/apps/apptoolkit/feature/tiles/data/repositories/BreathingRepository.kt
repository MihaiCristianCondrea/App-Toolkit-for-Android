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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingState
import kotlinx.coroutines.flow.StateFlow

/** Runs the guided breathing session. */
interface BreathingRepository {
    val breathingState: StateFlow<BreathingState>

    fun start()

    fun stop()

    companion object {
        /** How long, in milliseconds, each phase of a breath lasts. */
        const val DURATION_INHALE: Long = 4000L
        const val DURATION_HOLD_FULL: Long = 2000L
        const val DURATION_EXHALE: Long = 4000L
        const val DURATION_HOLD_EMPTY: Long = 1000L
    }
}
