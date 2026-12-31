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

/** Patterns that recognise what an issue report field holds. */
internal object IssueReportPatternConstants {
    val LINK: Regex = Regex(pattern = """(?i)(?:https?://|www\.)\S+""")

    val WHITESPACE: Regex = Regex(pattern = """\s+""")

    /**
     * A dotted local part, then a host of dotted labels ending in a top-level domain of two or
     * more letters. Letters and digits may be in any script, for internationalised addresses.
     */
    val EMAIL: Regex = Regex(
        pattern = """[\p{L}\p{N}_%+-]+(?:\.[\p{L}\p{N}_%+-]+)*@(?:[\p{L}\p{N}](?:[\p{L}\p{N}-]*[\p{L}\p{N}])?\.)+\p{L}{2,}""",
    )
}
