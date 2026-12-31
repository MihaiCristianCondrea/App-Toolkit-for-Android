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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** When using a tool counts as use. */
internal object ToolUsageConstants {
    /**
     * How long a tool used by looking at it, such as the compass, must stay open to count as used.
     * Opening and closing it straight away is not use.
     */
    val WATCHED_USE_DELAY: Duration = 5.seconds
}
