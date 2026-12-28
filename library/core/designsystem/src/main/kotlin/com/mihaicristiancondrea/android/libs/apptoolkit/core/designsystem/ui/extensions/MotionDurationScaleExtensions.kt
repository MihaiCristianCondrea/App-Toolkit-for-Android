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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.extensions

import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart

/**
 * Whether animations are on: the current answer first, then each change. Without a scale they are.
 *
 * Compose's scale for a window starts following Android's animation speed at its first read, and
 * stores that speed as state. [snapshotFlow] reads in a snapshot that allows no writes, so it must not
 * be the first reader: with any speed other than 1x that crashes the app. Collecting this flow reads
 * the scale once before [snapshotFlow] does.
 */
internal fun MotionDurationScale?.motionEnabled(): Flow<Boolean> {
    val isEnabled = { this?.scaleFactor != 0f }
    return snapshotFlow(block = isEnabled)
        .onStart { emit(isEnabled()) }
        .distinctUntilChanged()
}
