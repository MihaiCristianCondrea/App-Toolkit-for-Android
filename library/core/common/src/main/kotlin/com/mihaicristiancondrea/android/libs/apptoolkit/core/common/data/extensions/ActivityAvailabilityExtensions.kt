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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions

import android.app.Activity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner

/**
 * Whether this [Activity] is still alive and not undergoing a configuration change.
 *
 * Returns `false` when the activity is finishing, destroyed, or changing configurations, and
 * `true` otherwise.
 */
val Activity.isAvailable: Boolean
    get() = !isFinishing &&
        !isDestroyed &&
        !isChangingConfigurations

/**
 * Returns `true` when this [Activity] [isAvailable] and its lifecycle state is at least
 * [minimumState].
 *
 * When this [Activity] does not implement [LifecycleOwner], this check falls back to [isAvailable]
 * and returns `true` as long as the activity is not finishing, destroyed, or changing
 * configurations.
 *
 * @param minimumState The lowest [Lifecycle.State] required for the caller's operation.
 * @return `true` when the activity is available and satisfies [minimumState], or `false` otherwise.
 * @see isAvailable
 */
fun Activity.isAvailableAt(
    minimumState: Lifecycle.State,
): Boolean {
    if (!isAvailable) return false

    val owner = (this as? LifecycleOwner) ?: return true

    return owner.lifecycle.currentState
        .isAtLeast(minimumState)
}
