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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.mappers

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.models.ChangelogRelease
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.converters.markdownHeadings
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.converters.splitAtThematicBreaks
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.converters.trimReleaseMarkdown

private val date = Regex(pattern = """[A-Za-z]+[\t ]+\d{1,2},[\t ]+\d{4}""")
private val versionHeading = Regex(
    pattern = """(?:Version[\t ]+|v)?\[?(\d[^ \t\]]*)]?(?:[\t ]+[-:(].*|[\t ]*:.*)?""",
    option = RegexOption.IGNORE_CASE,
)
private val versionLine = Regex(
    pattern = """\*\*Version:\*\*[\t ]+(.+)""",
    option = RegexOption.IGNORE_CASE,
)

/**
 * Maps raw changelog Markdown into releases in document order and marks exact matches for
 * [currentVersion].
 */
internal fun String.toChangelogReleases(currentVersion: String): List<ChangelogRelease> {
    if (isBlank()) return emptyList()
    val lines = lines()
    val boundaries = mutableListOf<Int>()
    val titles = mutableListOf<String>()
    var releaseLevel: Int? = null

    lines.markdownHeadings().forEach { (index, level, title) ->
        val isUnreleased = title
            .removeSurrounding(prefix = "[", suffix = "]")
            .equals(other = "Unreleased", ignoreCase = true)
        val isRelease = date.matches(input = title) || versionHeading.matches(input = title) || isUnreleased
        val isWithinReleaseLevel = (releaseLevel == null) || (level <= releaseLevel)
        if (isRelease && isWithinReleaseLevel) {
            boundaries += index
            titles += title
            if (releaseLevel == null) {
                releaseLevel = level
            }
        }
    }

    if (boundaries.isEmpty()) {
        val sections = trim().splitAtThematicBreaks()
        if (sections.isEmpty()) return emptyList()
        return listOf(
            ChangelogRelease(
                heading = "",
                sections = sections,
                isCurrent = false,
            ),
        )
    }

    val releases = mutableListOf<ChangelogRelease>()
    val introduction = lines.subList(fromIndex = 0, toIndex = boundaries.first())
        .joinToString(separator = "\n")
        .trimReleaseMarkdown()
    if (introduction.isNotEmpty() && !introduction.equals(other = "# Changelog", ignoreCase = true)) {
        val introSections = introduction.splitAtThematicBreaks()
        if (introSections.isNotEmpty()) {
            releases += ChangelogRelease(
                heading = "",
                sections = introSections,
                isCurrent = false,
            )
        }
    }

    boundaries.forEachIndexed { index, start ->
        val end = boundaries.getOrNull(index = index + 1) ?: lines.size
        val body = lines.subList(fromIndex = start + 1, toIndex = end)
            .joinToString(separator = "\n")
            .trimReleaseMarkdown()
        val metadata = lines.subList(fromIndex = start + 1, toIndex = end)
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            .orEmpty()
        val versionMetadata = versionLine.matchEntire(input = metadata)
        val listedVersions = versionMetadata?.groupValues?.get(1)
            ?.split(',')
            ?.map { it.trim().removeSurrounding(delimiter = "`") }
            .orEmpty()
        val titleVersion = versionHeading.matchEntire(input = titles[index])?.groupValues?.get(1)
        val current = currentVersion.isNotBlank() &&
            (listedVersions + listOfNotNull(titleVersion)).any {
                it.equals(other = currentVersion.trim(), ignoreCase = true)
            }
        val versionMarkdown = if (versionMetadata != null) metadata else ""
        val releaseMarkdown = body.removePrefix(prefix = versionMarkdown).trimStart()
        releases += ChangelogRelease(
            heading = titles[index],
            sections = releaseMarkdown.splitAtThematicBreaks(),
            isCurrent = current,
            versionMarkdown = versionMarkdown,
        )
    }
    return releases
}
