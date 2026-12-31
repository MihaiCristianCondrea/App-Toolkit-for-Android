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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.constants

/** Patterns that find the releases in a changelog's Markdown. */
internal object ChangelogPatternConstants {
    /** An ATX heading: up to three spaces, one to six `#`, the title, and optional closing `#`s. */
    val HEADING: Regex = Regex(pattern = """^ {0,3}(#{1,6})[\t ]+(.+?)[\t ]*#*[\t ]*$""")

    /** Three or more of the same `-`, `*` or `_`, spaces allowed between, indented at most three. */
    val THEMATIC_BREAK: Regex = Regex(pattern = """^ {0,3}([-*_])(?:\s*\1){2,}\s*$""")

    /** A release heading that is a date, such as `December 29, 2026`. */
    val DATE: Regex = Regex(pattern = """[A-Za-z]+[\t ]+\d{1,2},[\t ]+\d{4}""")

    /** A release heading that is a version, such as `Version 1.2.0` or `[1.2.0] - 2026-12-29`. */
    val VERSION_HEADING: Regex = Regex(
        pattern = """(?:Version[\t ]+|v)?\[?(\d[^ \t\]]*)]?(?:[\t ]+[-:(].*|[\t ]*:.*)?""",
        option = RegexOption.IGNORE_CASE,
    )

    /** The `**Version:**` line under a heading that is a date. */
    val VERSION_LINE: Regex = Regex(
        pattern = """\*\*Version:\*\*[\t ]+(.+)""",
        option = RegexOption.IGNORE_CASE,
    )
}
