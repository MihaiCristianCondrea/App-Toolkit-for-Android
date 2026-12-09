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
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/** Verifies saved profiles in release artifacts without starting a device. */
abstract class ReleaseProfileArtifactsTask : DefaultTask() {
    @get:Internal abstract val aars: MapProperty<String, File>
    @get:Internal abstract val sourceProfiles: MapProperty<String, File>
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE)
    abstract val aarInputs: ConfigurableFileCollection
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE)
    abstract val sourceInputs: ConfigurableFileCollection
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val apkDirectory: DirectoryProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE)
    abstract val bundle: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE)
    abstract val mapping: RegularFileProperty

    @TaskAction
    fun verify() {
        for ((module, source) in sourceProfiles.get().toSortedMap()) {
            if (!source.isFile) continue
            val expected = source.useLines { profileLines(it).toSet() }
            check(expected.isNotEmpty()) { "$source is empty." }
            ZipFile(aars.get().getValue(module)).use { aar ->
                val entry = checkNotNull(aar.getEntry("baseline-prof.txt")) {
                    "$module AAR is missing baseline-prof.txt."
                }
                val packaged = aar.getInputStream(entry).bufferedReader().useLines { profileLines(it).toSet() }
                check(packaged == expected) { "$module AAR profile differs from $source." }
                logger.lifecycle("$module AAR: ${packaged.size} profile rules")
            }
        }
        check(mapping.get().asFile.length() > 0) { "Missing R8 release mapping." }
        val apks = apkDirectory.get().asFile.walkTopDown().filter { it.extension == "apk" }.toList()
        check(apks.isNotEmpty()) { "No release APK in ${apkDirectory.get().asFile}." }
        apks.forEach { verifyBinary(archive = it, directory = "assets/dexopt") }
        verifyBinary(
            archive = bundle.get().asFile,
            directory = "BUNDLE-METADATA/com.android.tools.build.profiles",
        )
    }

    private fun verifyBinary(archive: File, directory: String) {
        ZipFile(archive).use { zip ->
            val profile = checkNotNull(zip.getEntry("$directory/baseline.prof")) {
                "${archive.name} is missing the compiled Baseline Profile."
            }
            check(profile.size in 1 until 1_500_000L) {
                "${archive.name}: compiled Baseline Profile is ${profile.size} bytes. Expected under 1.5 MB."
            }
            check((zip.getEntry("$directory/baseline.profm")?.size ?: 0) > 0) {
                "${archive.name} is missing compiled profile metadata."
            }
            val header = zip.getInputStream(profile).use { it.readNBytes(4) }
            check(header.contentEquals(byteArrayOf(112, 114, 111, 0))) {
                "${archive.name} has an invalid ART profile header."
            }
            logger.lifecycle("${archive.name}: compiled Baseline Profile ${profile.size} bytes")
        }
    }
}
