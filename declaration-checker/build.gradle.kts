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

plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-compiler-embeddable:${libs.versions.kotlin.get()}")
    testImplementation(libs.test.junit.jupiter.api)
    testRuntimeOnly(libs.test.junit.jupiter.engine)
    testRuntimeOnly(libs.test.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("checkDeclarations") {
    group = "verification"
    description = "Checks Kotlin declarations in the library's and the sample's production source files."
    val sourceRoots = listOf("library", "sample").map { rootProject.layout.projectDirectory.dir("../$it") }
    sourceRoots.forEach { root ->
        inputs.files(root.asFileTree.matching {
            include("**/src/main/**/*.kt")
            exclude("**/build/**")
        }).withPathSensitivity(PathSensitivity.RELATIVE)
    }

    // Keep the parser's compiler classes out of the Gradle and AGP classpaths.
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.mihaicristiancondrea.android.apptoolkit.buildlogic.declarations.CheckDeclarationsKt")
    args(sourceRoots.map { it.asFile.absolutePath })
}
