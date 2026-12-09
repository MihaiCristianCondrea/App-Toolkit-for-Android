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

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

/** Adds device-free profile maintenance tasks to the root build. */
class BaselineProfilesPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val sampleProfiles = layout.projectDirectory.dir("sample/app/src/release/generated/baselineProfiles")
        val stagedProfiles = layout.buildDirectory.dir("baseline-profiles")
        val profileTasks = mapOf(
            "auditBaselineProfiles" to "audit",
            "distributeLibraryBaselineProfiles" to "stage",
            "validateGeneratedBaselineProfiles" to "validate",
        ).map { (name, operation) ->
            tasks.register<LibraryBaselineProfilesTask>(name) {
                group = "verification"
                description = when (operation) {
                    "audit" -> "Reports coverage and stale rules in current Baseline Profiles."
                    "stage" -> "Stages library Baseline Profiles from saved sample collection."
                    else -> "Verifies staged profiles against the sample collection and release classes."
                }
                mode.set(operation)
                sampleBaseline.set(sampleProfiles.file("baseline-prof.txt"))
                sampleStartup.set(sampleProfiles.file("startup-prof.txt"))
                if (operation == "stage") output.set(stagedProfiles)
                if (operation == "validate") {
                    staged.set(stagedProfiles)
                    mustRunAfter("distributeLibraryBaselineProfiles")
                }
            }
        }
        val releaseCheck = tasks.register<ReleaseProfileArtifactsTask>("verifyReleaseProfileArtifacts") {
            group = "verification"
            description = "Checks the release AAR, APK and AAB Baseline Profile entries."
        }
        val sample = project(":sample:app")
        sample.pluginManager.withPlugin("com.android.application") {
            sample.extensions.configure<ApplicationAndroidComponentsExtension> {
                onVariants(selector().withName("release")) { variant ->
                    releaseCheck.configure {
                        apkDirectory.set(variant.artifacts.get(SingleArtifact.APK))
                        bundle.set(variant.artifacts.get(SingleArtifact.BUNDLE))
                        mapping.set(variant.artifacts.get(SingleArtifact.OBFUSCATION_MAPPING_FILE))
                    }
                }
            }
        }
        subprojects.filter { it.path.startsWith(":library:") && it.path != ":library:core:testing" }
            .forEach { library ->
                library.pluginManager.withPlugin("com.android.library") {
                    library.extensions.configure<LibraryAndroidComponentsExtension> {
                        onVariants(selector().withName("release")) { variant ->
                            val archive = variant.artifacts.get(SingleArtifact.AAR)
                            val module = library.path.removePrefix(":").replace(':', '/')
                            val shippedProfile = library.layout.projectDirectory.file("src/main/baseline-prof.txt")
                            profileTasks.forEach { task ->
                                task.configure {
                                    aars.put(module, archive.map { it.asFile })
                                    aarInputs.from(archive)
                                }
                            }
                            releaseCheck.configure {
                                aars.put(module, archive.map { it.asFile })
                                aarInputs.from(archive)
                                sourceProfiles.put(module, shippedProfile.asFile)
                                sourceInputs.from(shippedProfile)
                            }
                        }
                    }
                }
            }
    }
}
