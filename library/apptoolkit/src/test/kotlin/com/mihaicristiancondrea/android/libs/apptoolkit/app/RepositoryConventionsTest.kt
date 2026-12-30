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

package com.mihaicristiancondrea.android.libs.apptoolkit.app

import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Guards repository naming and package layout in every active Android module. Where a repository
 * lives is checked by `checkModuleBoundaries`.
 */
class RepositoryConventionsTest {

    @Test
    fun `repository implementations do not use Impl naming`() {
        val legacyNames = productionSources()
            .filter { source ->
                source.name.contains(REPOSITORY_IMPL) ||
                        REPOSITORY_IMPL_DECLARATION.containsMatchIn(source.readText())
            }
            .map { it.relativePath() }

        assertEquals(emptyList(), legacyNames)
    }

    @Test
    fun productionPackagesMatchSourceDirectories() {
        val misplaced = productionSources().filter { source ->
            val declaredPackage = Regex("(?m)^package\\s+([A-Za-z0-9_.]+)")
                .find(source.readText())?.groupValues?.get(1)
            declaredPackage == null ||
                !source.parentPath().endsWith("/" + declaredPackage.replace('.', '/'))
        }.map { it.relativePath() }
        assertEquals(emptyList(), misplaced)
    }

    @Test
    fun storageAndDeviceInspectionDoNotImportUiHelpers() {
        val consumers = productionSources().filter { source ->
            val path = source.relativePath()
            path.startsWith("library/feature/issuereporter/") && "/data/" in path
        }
        assertTrue(consumers.isNotEmpty())
        val violations = consumers.filter { source ->
            Regex("(?m)^import\\s+[^\\r\\n]*\\.core\\.ui\\.")
                .containsMatchIn(source.readText())
        }.map { it.relativePath() }
        assertEquals(emptyList(), violations)
    }

    private fun productionSources(): List<File> = ACTIVE_SOURCE_ROOTS
        .flatMap { directory ->
            File(repositoryRoot, directory)
                .walkTopDown()
                .onEnter { it.name !in IGNORED_DIRECTORIES }
                .toList()
        }
        .filter { it.isFile && it.extension == KOTLIN_EXTENSION }
        .filter { MAIN_SOURCE_SET in it.invariantPath() }

    private fun File.parentPath(): String = parentFile?.invariantPath().orEmpty()

    private fun File.invariantPath(): String = path.replace(File.separatorChar, '/')

    /** Matches prefixed repository class names too, which a literal `class RepositoryImpl` would miss. */
    private fun File.relativePath(): String = relativeTo(repositoryRoot).invariantPath()

    private companion object {
        val ACTIVE_SOURCE_ROOTS: List<String> = listOf("library", "sample")
        val IGNORED_DIRECTORIES: Set<String> = setOf("build", ".gradle")
        const val MAIN_SOURCE_SET = "/src/main/"
        const val KOTLIN_EXTENSION = "kt"

        const val REPOSITORY_IMPL = "RepositoryImpl"

        val REPOSITORY_IMPL_DECLARATION = Regex("""class\s+\w*RepositoryImpl\b""")
        const val SETTINGS_FILE = "settings.gradle.kts"

        val repositoryRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
            .firstOrNull { File(it, SETTINGS_FILE).isFile }
            ?: error("Could not locate $SETTINGS_FILE above ${File("").absolutePath}")
    }
}
