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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.converters

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.models.MarkdownHeading

/** An ATX heading: up to three spaces, one to six `#`, the title, and optional closing `#`s. */
private val heading = Regex(pattern = """^ {0,3}(#{1,6})[\t ]+(.+?)[\t ]*#*[\t ]*$""")

/** Three or more of the same `-`, `*` or `_`, spaces allowed between, indented at most three. */
private val thematicBreak = Regex(pattern = """^ {0,3}([-*_])(?:\s*\1){2,}\s*$""")

/** The ATX headings among these Markdown lines, in order, skipping lines inside code fences. */
internal fun List<String>.markdownHeadings(): List<MarkdownHeading> {
    val fence = MarkdownFence()
    return mapIndexedNotNull { index, line ->
        if (fence.consume(line = line)) return@mapIndexedNotNull null
        val match = heading.matchEntire(input = line) ?: return@mapIndexedNotNull null
        MarkdownHeading(
            lineIndex = index,
            level = match.groupValues[1].length,
            title = match.groupValues[2],
        )
    }
}

/**
 * Splits Markdown at its thematic breaks (`---`, `***` or `___` on a line of their own) and drops
 * blank sections.
 *
 * A break counts only after a blank line, or at the start: under a line of text, `---` underlines
 * a heading instead. Lines inside a fenced code block are never breaks.
 */
internal fun String.splitAtThematicBreaks(): List<String> {
    val parts = mutableListOf<String>()
    val current = StringBuilder()
    val fence = MarkdownFence()
    var previousBlank = true
    lineSequence().forEach { line ->
        val trimmed = line.trim()
        val fenced = fence.consume(line = line)
        if (!fenced && previousBlank && thematicBreak.matches(input = line)) {
            parts += current.toString()
            current.clear()
        } else {
            current.appendLine(line)
        }
        previousBlank = trimmed.isEmpty()
    }
    parts += current.toString()
    return parts.mapNotNull { part -> part.trim().takeIf { it.isNotEmpty() } }
}

/** Removes a trailing thematic break while keeping literal text and fenced Markdown intact. */
internal fun String.trimReleaseMarkdown(): String {
    val lines = trimEnd().lines()
    if ((lines.size < 2) || lines[lines.lastIndex - 1].isNotBlank() || !thematicBreak.matches(input = lines.last())) {
        return trim()
    }
    val fence = MarkdownFence()
    for (index in 0 until lines.lastIndex) {
        fence.consume(line = lines[index])
    }
    return if (fence.consume(line = lines.last())) {
        trim()
    } else {
        lines.dropLast(n = 1).joinToString(separator = "\n").trim()
    }
}

/** Tracks backtick and tilde code fences across consecutive Markdown lines. */
internal class MarkdownFence {
    private var marker: Char? = null
    private var length: Int = 0

    /** True for every line belonging to a fence, including its opening and closing lines. */
    fun consume(line: String): Boolean {
        val wasOpen = marker != null
        val indent = line.takeWhile { it == ' ' }.length
        if (indent > 3) return wasOpen
        val text = line.substring(startIndex = indent)
        val character = text.firstOrNull()
        if ((character != '`') && (character != '~')) return wasOpen
        val run = text.takeWhile { it == character }.length
        val suffix = text.substring(startIndex = run)
        if (wasOpen) {
            if ((character == marker) && (run >= length) && suffix.isBlank()) marker = null
            return true
        }
        if ((run < 3) || ((character == '`') && ('`' in suffix))) return false
        marker = character
        length = run
        return true
    }
}
