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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.mappers

import androidx.compose.material3.MotionScheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.MotionTempo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.motion.BriskMotionScheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.motion.CalmMotionScheme

/** The Material [MotionScheme] this tempo moves with. */
fun MotionTempo.motionScheme(): MotionScheme = when (this) {
    MotionTempo.Calm -> CalmMotionScheme
    MotionTempo.Standard -> MotionScheme.expressive()
    MotionTempo.Brisk -> BriskMotionScheme
}
