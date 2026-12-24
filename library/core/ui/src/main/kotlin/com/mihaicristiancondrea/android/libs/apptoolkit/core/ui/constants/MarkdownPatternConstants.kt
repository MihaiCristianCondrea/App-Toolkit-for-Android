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

/** Patterns of the Markdown that a text field highlights. */
internal object MarkdownPatternConstants {
    /** Matches an unclosed fence too, so a block highlights while it is still being typed. */
    val FENCED_CODE = Regex("```[\\s\\S]*?(?:```|$)")

    val INLINE_CODE = Regex("`[^`\\n]+`")

    val HEADING = Regex("(?m)^(#{1,6})\\s+.*$")

    val QUOTE = Regex("(?m)^[ \\t]*>.*$")

    val LIST_ITEM = Regex("(?m)^([ \\t]*)([-*+]|\\d+[.)])\\s")

    /** Requires non-blank content, so `**` on its own is not treated as an empty span. */
    val BOLD = Regex("(\\*\\*|__)(?=\\S)(.+?)(?<=\\S)\\1")

    /** Single markers only: the lookarounds keep this off the `**` of a bold span. */
    val ITALIC = Regex("(?<![*_\\w])([*_])(?=\\S)([^*_\\n]+?)(?<=\\S)\\1(?![*_\\w])")

    val STRIKETHROUGH = Regex("(~~)(?=\\S)(.+?)(?<=\\S)~~")

    val LINK = Regex("\\[([^\\[\\]\\n]*)]\\(([^)\\s]*)\\)")
}
