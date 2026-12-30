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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.states

import androidx.compose.runtime.Stable
import androidx.compose.runtime.State

/**
 * An access one screen needs, from `rememberPermissionRequest` for a permission Android asks for in
 * a dialog, or from `rememberSettingsAccessRequest` for one that only a settings page grants.
 */
@Stable
class AccessRequest internal constructor(
    private val granted: State<Boolean>,
    private val settings: State<Boolean>,
    private val ask: () -> Unit,
) {
    /**
     * Whether the app has the access now. It is read when the screen opens and each time it
     * resumes, so a change made in the settings shows as soon as the person comes back.
     */
    val isGranted: Boolean
        get() = granted.value

    /** Whether [request] opens the settings instead of a dialog, for a button that says where it leads. */
    val opensSettings: Boolean
        get() = settings.value

    /**
     * Asks for the access. Call it from a click, next to what the access is for. When the app has
     * the access already, it only reports so.
     */
    fun request() = ask()
}
