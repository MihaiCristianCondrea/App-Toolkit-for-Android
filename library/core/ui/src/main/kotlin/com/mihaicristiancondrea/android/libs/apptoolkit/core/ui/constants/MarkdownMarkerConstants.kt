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

/** Markers that the Markdown toolbar inserts. */
internal object MarkdownMarkerConstants {
    const val BOLD_MARKER: String = "**"
    const val ITALIC_MARKER: String = "_"
    const val INLINE_CODE_MARKER: String = "`"
    const val BULLET_PREFIX: String = "- "
    const val QUOTE_PREFIX: String = "> "
    const val CODE_FENCE: String = "```"
    val NUMBERED_PREFIX = Regex("^\\d+[.)] ")
}
