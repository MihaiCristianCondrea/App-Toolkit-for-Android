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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** Timing of the entrances on a status page: the illustration first, then the title, the message and the cards. */
internal object StatusEntranceConstants {
    /** The Material emphasized curve: a quick start that settles slowly. */
    val EMPHASIZED_EASING: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Passes the target a little before it settles, for something that pops in. */
    val OVERSHOOT_EASING: Easing = CubicBezierEasing(0.34f, 1.35f, 0.64f, 1f)

    const val POP_DURATION_MILLIS: Int = 480
    const val RISE_DURATION_MILLIS: Int = 420

    const val TITLE_DELAY_MILLIS: Int = 260
    const val MESSAGE_DELAY_MILLIS: Int = 340

    /** When the first card under the texts enters, and how much later each next one does. */
    const val CARDS_DELAY_MILLIS: Int = 420
    const val CARD_STAGGER_MILLIS: Int = 80
}
