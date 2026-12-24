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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.domain.constants

/** Length and content limits of an issue report. */
object IssueReportValidationConstants {
    const val TITLE_MIN_LENGTH: Int = 10

    const val TITLE_MAX_LENGTH: Int = 120

    const val TITLE_MIN_LETTERS: Int = 6

    const val DESCRIPTION_MIN_LENGTH: Int = 40

    const val DESCRIPTION_MAX_LENGTH: Int = 5_000

    const val DESCRIPTION_MIN_LETTERS: Int = 20

    /** The longest address SMTP delivers to. */
    const val EMAIL_MAX_LENGTH: Int = 254

    /** Fewer distinct letters than this is a key held down, not a sentence. */
    const val MIN_DISTINCT_LETTERS: Int = 4

    /** Repeats of one unit that make a text repetitive rather than emphatic. */
    const val MIN_REPEATS: Int = 3
}
