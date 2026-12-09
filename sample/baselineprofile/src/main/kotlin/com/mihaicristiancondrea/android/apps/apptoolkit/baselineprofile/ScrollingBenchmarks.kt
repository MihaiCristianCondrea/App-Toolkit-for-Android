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

package com.mihaicristiancondrea.android.apps.apptoolkit.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScrollingBenchmarks {
    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun catalogWithoutProfile() = catalog(CompilationMode.None())

    @Test
    fun catalogWithProfile() = catalog(
        CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
    )

    @Test
    fun navigationAndSheetsWithoutProfile() = navigationAndSheets(CompilationMode.None())

    @Test
    fun navigationAndSheetsWithProfile() = navigationAndSheets(
        CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
    )

    private fun catalog(compilation: CompilationMode) = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = compilation,
        iterations = 5,
        setupBlock = {
            startActivityAndWait()
            awaitCatalog()
        },
    ) {
        scrollCatalog()
    }

    private fun navigationAndSheets(compilation: CompilationMode) = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = compilation,
        iterations = 5,
        setupBlock = {
            startActivityAndWait()
            awaitCatalog()
        },
    ) {
        openTab(tabIndex = TAB_MEASURE, workspaceTag = WORKSPACE_MEASURE)
        scrollWorkspace(workspaceTag = WORKSPACE_MEASURE, flings = 2)
        openAndCloseTool(workspaceTag = WORKSPACE_MEASURE, toolId = TOOL_UNIT_CONVERTER)
        openTab(tabIndex = TAB_QUICK_TOOLS, workspaceTag = WORKSPACE_QUICK_TOOLS)
    }
}
