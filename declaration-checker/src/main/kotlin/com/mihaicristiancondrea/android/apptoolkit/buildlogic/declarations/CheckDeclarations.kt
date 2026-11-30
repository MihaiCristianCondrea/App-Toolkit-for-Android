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

package com.mihaicristiancondrea.android.apptoolkit.buildlogic.declarations

import java.io.File

fun main(args: Array<String>) {
    val roots = args.map(::File)
    roots.forEach { root -> require(root.isDirectory) { "Source root does not exist: $root" } }
    val files = roots.flatMap { root ->
        root.walkTopDown()
            .onEnter { it.name != "build" }
            .filter { it.extension == "kt" && "/src/main/" in it.invariantSeparatorsPath }
            .map { file -> file to file.relativeTo(root.parentFile).invariantSeparatorsPath }
            .toList()
    }
    val violations = KotlinDeclarationPlacement().use { checker ->
        files.flatMap { (file, relativePath) -> checker.violations(relativePath = relativePath, source = file.readText()) }
    }
    check(violations.isEmpty()) { violations.sorted().joinToString(separator = "\n") }
    println("Checked Kotlin declaration placement in ${files.size} production files.")
}
