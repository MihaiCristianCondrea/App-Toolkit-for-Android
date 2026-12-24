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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.constants

/** Limits on repeated issue reports. */
internal object IssueReportLimitConstants {
    /** How long after a filed report the next one is held back. */
    const val COOLDOWN_MILLIS: Long = 5 * 60 * 1_000L

    /** How long the same report is refused after it was filed. */
    const val DUPLICATE_WINDOW_MILLIS: Long = 24 * 60 * 60 * 1_000L

    /** Fingerprints kept; older ones fall out even inside the duplicate window. */
    const val MAX_RECENT_REPORTS: Int = 10
}
