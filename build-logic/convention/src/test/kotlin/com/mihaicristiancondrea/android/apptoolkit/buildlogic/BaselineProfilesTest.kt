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

package com.mihaicristiancondrea.android.apptoolkit.buildlogic

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.gradle.testfixtures.ProjectBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes

class BaselineProfilesTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun readsExactClassAndMethodTargets() {
        val file = temporaryFolder.newFile().apply {
            writeText("# comment\n\nLtoolkit/Shell;\nHSLtoolkit/Shell;->render(I)V\n")
        }
        assertEquals(
            mapOf(
                "Ltoolkit/Shell;" to "Ltoolkit/Shell;",
                "Ltoolkit/Shell;->render(I)V" to "HSLtoolkit/Shell;->render(I)V",
            ),
            readGeneratedRules(file = file),
        )
    }

    @Test
    fun rejectsDuplicatesByTargetAndRejectsWildcards() {
        val file = temporaryFolder.newFile()
        file.writeText("HLtoolkit/Shell;->render(I)V\nPLtoolkit/Shell;->render(I)V\n")
        assertThrows(IllegalStateException::class.java) { readGeneratedRules(file = file) }
        file.writeText("Ltoolkit/**;\n")
        assertThrows(IllegalStateException::class.java) { readGeneratedRules(file = file) }
        file.writeText("# Empty\n")
        assertThrows(IllegalStateException::class.java) { readGeneratedRules(file = file) }
    }

    @Test
    fun readsExactBytecodeOwnershipForSharedPackage() {
        val root = createArchive(name = "root", owner = "toolkit/Toolkit")
        val nested = createArchive(name = "nested", owner = "toolkit/ToolkitKt\$Generated")
        assertEquals(
            mapOf("Ltoolkit/Toolkit;" to setOf("render(I)V")),
            readProfileClasses(archive = root),
        )
        assertEquals(
            mapOf("Ltoolkit/ToolkitKt\$Generated;" to setOf("render(I)V")),
            readProfileClasses(archive = nested),
        )
    }

    @Test
    fun stagesOnlyOwnedRulesAndValidatesOutputs() {
        val project = ProjectBuilder.builder().withProjectDir(temporaryFolder.root).build()
        val required = listOf(
            "core/designsystem", "core/ui", "feature/theme", "navigation", "shell",
        )
        val owners = required.mapIndexed { index, module ->
            "library/$module" to "toolkit/Feature$index"
        }.toMap()
        val archives = owners.entries.mapIndexed { index, (module, owner) ->
            module to createArchive(name = "feature$index", owner = owner)
        }.toMap()
        val baseline = temporaryFolder.newFile("baseline-prof.txt").apply {
            writeText(
                owners.values.joinToString("\n") { "HL$it;->render(I)V" } +
                    "\nLsample/Main;\nLthird/Party;\nHLtoolkit/Feature0;->\$r8\$lambda\$bridge()V\n"
            )
        }
        val startup = temporaryFolder.newFile("startup-prof.txt").apply {
            writeText("PLtoolkit/Feature0;->render(I)V\n")
        }
        val stagedDirectory = temporaryFolder.newFolder()
        val stage = project.tasks.register("stageProfiles", LibraryBaselineProfilesTask::class.java).get().apply {
            mode.set("stage")
            aars.set(archives)
            sampleBaseline.set(baseline)
            sampleStartup.set(startup)
            output.set(stagedDirectory)
        }
        stage.process()
        val validate = project.tasks.register("validateProfiles", LibraryBaselineProfilesTask::class.java).get().apply {
            mode.set("validate")
            aars.set(archives)
            sampleBaseline.set(baseline)
            sampleStartup.set(startup)
            staged.set(stagedDirectory)
        }
        validate.process()
        val designProfile = stagedDirectory.resolve("library/core/designsystem/src/main/baseline-prof.txt")
        assertEquals("HLtoolkit/Feature0;->render(I)V\n", designProfile.readText())
        designProfile.appendText("Lsample/Main;\n")
        assertThrows(IllegalStateException::class.java) { validate.process() }

        baseline.appendText("HLtoolkit/Feature0;->render(J)V\n")
        assertThrows(IllegalStateException::class.java) { stage.process() }
    }

    private fun createArchive(name: String, owner: String): java.io.File {
        val bytecode = ClassWriter(0).apply {
            visit(Opcodes.V21, Opcodes.ACC_PUBLIC or Opcodes.ACC_ABSTRACT, owner, null, "java/lang/Object", null)
            visitMethod(Opcodes.ACC_PUBLIC or Opcodes.ACC_ABSTRACT, "render", "(I)V", null, null).visitEnd()
            visitEnd()
        }
        val jar = ByteArrayOutputStream()
        ZipOutputStream(jar).use { zip ->
            zip.putNextEntry(ZipEntry("$owner.class"))
            zip.write(bytecode.toByteArray())
        }
        val archive = temporaryFolder.newFile("$name.aar")
        ZipOutputStream(archive.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("classes.jar"))
            zip.write(jar.toByteArray())
        }
        return archive
    }
}
