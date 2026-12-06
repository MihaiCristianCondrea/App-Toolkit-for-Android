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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.models

/**
 * One ATX heading of a Markdown document.
 *
 * @property lineIndex The heading's zero-based line in the document.
 * @property level The number of `#` marks, from 1 to 6.
 * @property title The heading text without its marks.
 */
internal data class MarkdownHeading(
    val lineIndex: Int,
    val level: Int,
    val title: String,
)
