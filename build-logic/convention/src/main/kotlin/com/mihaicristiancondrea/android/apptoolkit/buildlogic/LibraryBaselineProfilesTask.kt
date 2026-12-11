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

import java.io.File
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

/** Audits existing profiles or partitions a saved sample collection by release AAR ownership. */
abstract class LibraryBaselineProfilesTask : DefaultTask() {
    @get:Internal abstract val aars: MapProperty<String, File>
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE)
    abstract val aarInputs: ConfigurableFileCollection
    @get:Input abstract val mode: Property<String>
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE)
    abstract val sampleBaseline: RegularFileProperty
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE)
    abstract val sampleStartup: RegularFileProperty
    @get:InputFiles @get:Optional @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val staged: DirectoryProperty
    @get:OutputDirectory @get:Optional abstract val output: DirectoryProperty

    @TaskAction
    fun process() {
        val audit = mode.get() == "audit"
        val baseline = readGeneratedRules(file = sampleBaseline.get().asFile)
        val startup = readGeneratedRules(file = sampleStartup.get().asFile)
        val baselineOnly = baseline.keys - startup.keys
        val startupOnly = startup.keys - baseline.keys
        logger.lifecycle(
            "Sample profiles: baseline=${baseline.size}, startup=${startup.size}, " +
                "baseline-only=${baselineOnly.size}, startup-only=${startupOnly.size}"
        )
        check(audit || (baselineOnly.isNotEmpty() && startupOnly.isEmpty())) {
            "Expected Startup Profile rules to be a proper subset of the Baseline Profile. Recollect all journeys."
        }
        val owners = mutableMapOf<String, String>()
        val modules = aars.get().toSortedMap().mapValues { (module, archive) ->
            readProfileClasses(archive = archive).also { classes ->
                for (descriptor in classes.keys) {
                    val previous = owners.put(descriptor, module)
                    check(previous == null) { "$descriptor is owned by both $previous and $module." }
                }
            }
        }
        val rulesByModule = mutableMapOf<String, MutableList<String>>()
        val unresolved = mutableListOf<String>()
        var external = 0
        var synthetic = 0
        for ((target, rule) in baseline) {
            val descriptor = target.substringBefore("->")
            val method = target.substringAfter("->", "")
            val owner = owners[descriptor]
            when {
                owner != null && (method.isEmpty() || method in modules.getValue(owner).getValue(descriptor)) -> {
                    rulesByModule.getOrPut(owner) { mutableListOf() }.add(rule)
                }
                isAppBuildGenerated(descriptor = descriptor, method = method) -> synthetic++
                owner != null -> unresolved.add("$owner: $target")
                descriptor.startsWith("Lcom/mihaicristiancondrea/android/libs/apptoolkit/") -> {
                    unresolved.add(target)
                }
                else -> external++
            }
        }
        logger.lifecycle("Sample/dependency rules excluded: $external. App-build generated rules excluded: $synthetic.")
        val expected = mutableMapOf<String, String>()
        val required = setOf(
            "library/core/designsystem", "library/core/ui", "library/feature/theme",
            "library/navigation", "library/shell",
        )
        for ((module, classes) in modules) {
            val rules = rulesByModule[module].orEmpty()
            logger.lifecycle("$module: ${rules.size} rules across ${classes.size} compiled classes")
            if (audit) {
                ZipFile(aars.get().getValue(module)).use { zip ->
                    zip.getEntry("baseline-prof.txt")?.let { entry ->
                        val lines = zip.getInputStream(entry).bufferedReader().useLines { profileLines(it).toList() }
                        val matchedClasses = mutableSetOf<String>()
                        val unmatched = lines.filter { line ->
                            val pattern = line.dropWhile { it in "HSP" }.substringBefore("->").removeSuffix(";") + ";"
                            val matcher = Regex(pattern.split('*').joinToString(".*") { Regex.escape(it) })
                            val matching = classes.keys.filter { matcher.matches(it) }
                            matchedClasses.addAll(matching)
                            matching.isEmpty()
                        }
                        val missingDescriptors = rules.map { it.dropWhile { flag -> flag in "HSP" }.substringBefore("->") }
                            .toSet() - matchedClasses
                        val packageWildcards = lines.count { "/**" in it }
                        val missingTerminators = lines.count { "->" in it && !it.substringBefore("->").endsWith(';') }
                        logger.lifecycle(
                            "  Packaged: ${lines.size} rules, ${lines.size - lines.distinct().size} duplicates, " +
                                "$packageWildcards package wildcards, $missingTerminators missing class terminators, " +
                                "${matchedClasses.size} matched classes, ${missingDescriptors.size} collected classes outside patterns"
                        )
                        if (unmatched.isNotEmpty()) {
                            logger.lifecycle("  Unmatched class patterns (${unmatched.size}): ${unmatched.take(8).joinToString()}")
                        }
                    }
                }
            } else {
                check(rules.isNotEmpty() || module !in required) {
                    "No executed rules for $module. Keep its fallback and check the collection."
                }
                if (rules.isNotEmpty()) {
                    expected["$module/src/main/baseline-prof.txt"] = rules.sorted().joinToString("\n", postfix = "\n")
                }
            }
        }
        if (unresolved.isNotEmpty()) {
            val message = "${unresolved.size} unresolved Toolkit targets: ${unresolved.take(12).joinToString()}"
            if (audit) logger.warn(message) else error(message)
        }
        if (audit) return
        if (mode.get() == "stage") {
            val directory = output.get().asFile
            check(directory.deleteRecursively()) { "Could not clear $directory" }
            for ((path, contents) in expected) {
                directory.resolve(path).apply {
                    parentFile.mkdirs()
                    writeText(contents)
                }
            }
            logger.lifecycle("Staged ${expected.size} library profiles in $directory")
        } else {
            val directory = staged.get().asFile
            val actual = directory.walkTopDown().filter(File::isFile).associateBy { it.relativeTo(directory).invariantSeparatorsPath }
            check(actual.keys == expected.keys) {
                "Missing profiles: ${expected.keys - actual.keys}. Unexpected profiles: ${actual.keys - expected.keys}."
            }
            for ((path, contents) in expected) {
                val module = path.substringBefore("/src/main/")
                val file = actual.getValue(path)
                val stagedRules = readGeneratedRules(file = file)
                for (target in stagedRules.keys) {
                    val descriptor = target.substringBefore("->")
                    val owner = owners[descriptor]
                    check(owner == module) {
                        "$path contains $target from ${owner ?: "outside the Toolkit release AARs"}."
                    }
                    val method = target.substringAfter("->", "")
                    check(method.isEmpty() || method in modules.getValue(module).getValue(descriptor)) {
                        "$path has an unresolved method: $target."
                    }
                }
                check(file.readText() == contents) {
                    "$path differs from the verified rules. Run distributeLibraryBaselineProfiles."
                }
            }
            logger.lifecycle("Validated ${expected.size} staged library profiles.")
        }
    }
}

internal fun isAppBuildGenerated(descriptor: String, method: String): Boolean {
    val simpleClass = descriptor.removeSuffix(";").substringAfterLast('/')
    return simpleClass == "R" || simpleClass.startsWith("R\$") ||
        "\$\$ExternalSynthetic" in simpleClass || method.startsWith("\$r8\$lambda\$")
}

internal fun profileLines(lines: Sequence<String>): Sequence<String> =
    lines.map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith('#') }

internal fun readGeneratedRules(file: File): Map<String, String> {
    check(file.isFile) { "Missing profile: $file" }
    val rules = linkedMapOf<String, String>()
    val exactRule = Regex("""[HSP]*(L[^;*+ ]+;(?:->[^ (*+]+\([^ *+]*\)[^ *+]*)?)""")
    file.useLines { lines ->
        for (line in profileLines(lines)) {
            val target = checkNotNull(exactRule.matchEntire(line)?.groupValues?.get(1)) {
                "$file contains a non-exact or malformed rule: $line"
            }
            check(rules.put(target, line) == null) { "$file contains a duplicate target: $target" }
        }
    }
    check(rules.isNotEmpty()) { "Empty profile: $file" }
    return rules
}

internal fun readProfileClasses(archive: File): Map<String, Set<String>> {
    val classes = mutableMapOf<String, Set<String>>()
    ZipFile(archive).use { aar ->
        val jar = checkNotNull(aar.getEntry("classes.jar")) { "Missing classes.jar in $archive" }
        ZipInputStream(aar.getInputStream(jar)).use { entries ->
            while (true) {
                val entry = entries.nextEntry ?: break
                if (!entry.name.endsWith(".class")) continue
                val reader = ClassReader(entries.readBytes())
                val methods = mutableSetOf<String>()
                reader.accept(object : ClassVisitor(Opcodes.ASM9) {
                    override fun visitMethod(
                        access: Int,
                        name: String,
                        descriptor: String,
                        signature: String?,
                        exceptions: Array<out String>?,
                    ): MethodVisitor? {
                        methods.add(name + descriptor)
                        return null
                    }
                }, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
                classes["L${reader.className};"] = methods
            }
        }
    }
    return classes
}
