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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models

/**
 * How quickly the app moves: the springs every Material component, entrance and transition takes
 * from `MaterialTheme.motionScheme`. Spatial springs move, scale and reshape; effects springs fade
 * and change colour. Each tempo keeps Material's three speeds, default, fast and slow, in step.
 */
enum class MotionTempo {
    /**
     * Unhurried: about half a second for a default movement, with fades that run alongside it
     * rather than finishing first. The pace of a calm, deliberate app.
     */
    Calm,

    /** Material 3 Expressive's own springs. */
    Standard,

    /** Quick: about half the time of [Standard]. */
    Brisk,
}
