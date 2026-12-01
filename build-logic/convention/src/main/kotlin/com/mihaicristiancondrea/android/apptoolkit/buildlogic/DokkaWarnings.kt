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

import org.gradle.api.Action
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.kotlin.dsl.withType
import org.jetbrains.dokka.gradle.tasks.DokkaGenerateTask

fun Project.checkDokkaWarnings() {
    tasks.withType<DokkaGenerateTask>().configureEach {
        doLast(CheckDokkaWarnings)
    }
}

private object CheckDokkaWarnings : Action<Task> {
    override fun execute(task: Task) {
        val log = (task as DokkaGenerateTask).workerLogFile.get().asFile
        val warnings = log.useLines { lines ->
            lines.filter { it.startsWith("[WARN]") }
                .filterNot {
                    it.contains("`androidx.lifecycle.Lifecycle.State` is unresolved in androidx.core.view/MenuHost/addMenuProvider/")
                }
                .distinct()
                .toList()
        }
        if (warnings.isNotEmpty()) {
            throw GradleException("Unexpected Dokka warnings in ${task.path}:\n" + warnings.joinToString("\n"))
        }
    }
}
