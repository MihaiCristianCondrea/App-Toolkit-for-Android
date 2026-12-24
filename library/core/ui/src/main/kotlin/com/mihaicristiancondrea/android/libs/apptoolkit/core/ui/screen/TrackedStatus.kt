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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.TrackedStatusConstants

/**
 * A status that [ScreenHost] can report in the `screen_state` analytics event.
 *
 * [Loadable] implements it. A screen with statuses of its own implements it too, to have them
 * tracked like the Toolkit's.
 */
interface TrackedStatus {
    /** The `state` parameter of the `screen_state` event. */
    val trackingLabel: String

    /**
     * Whether [ScreenHost] sends this status as a `screen_state` event. By default only [TrackedStatusConstants.ERROR] and
     * [TrackedStatusConstants.NO_DATA] are sent: they are the outcomes worth counting. Loading and showing content happen
     * on almost every visit, so as events they only added volume. A status of its own that is worth
     * counting overrides this.
     */
    val isReported: Boolean
        get() = trackingLabel == TrackedStatusConstants.ERROR || trackingLabel == TrackedStatusConstants.NO_DATA
}
