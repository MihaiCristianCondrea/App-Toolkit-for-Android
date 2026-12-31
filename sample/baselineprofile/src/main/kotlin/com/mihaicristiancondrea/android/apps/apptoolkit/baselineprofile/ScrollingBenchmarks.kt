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

import android.os.SystemClock
import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.baselineprofile.constants.AppJourneyConstants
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

    @Test
    fun bubbleLevelWithoutProfile() = bubbleLevel(CompilationMode.None())

    @Test
    fun bubbleLevelWithProfile() = bubbleLevel(
        CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
    )

    private fun catalog(compilation: CompilationMode) = rule.measureRepeated(
        packageName = AppJourneyConstants.TARGET_PACKAGE,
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

    /** The level redraws with every movement of the phone, so its sheet is watched for a while after it opens. */
    private fun bubbleLevel(compilation: CompilationMode) = rule.measureRepeated(
        packageName = AppJourneyConstants.TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = compilation,
        iterations = 5,
        setupBlock = {
            startActivityAndWait()
            awaitCatalog()
        },
    ) {
        openTool(workspaceTag = AppJourneyConstants.WORKSPACE_QUICK_TOOLS, toolId = AppJourneyConstants.TOOL_BUBBLE_LEVEL)
        SystemClock.sleep(AppJourneyConstants.LIVE_TOOL_WATCH_MS)
        closeTool(toolId = AppJourneyConstants.TOOL_BUBBLE_LEVEL)
    }

    private fun navigationAndSheets(compilation: CompilationMode) = rule.measureRepeated(
        packageName = AppJourneyConstants.TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = compilation,
        iterations = 5,
        setupBlock = {
            startActivityAndWait()
            awaitCatalog()
        },
    ) {
        openTab(tabIndex = AppJourneyConstants.TAB_MEASURE, workspaceTag = AppJourneyConstants.WORKSPACE_MEASURE)
        scrollWorkspace(workspaceTag = AppJourneyConstants.WORKSPACE_MEASURE, flings = 2)
        openAndCloseTool(workspaceTag = AppJourneyConstants.WORKSPACE_MEASURE, toolId = AppJourneyConstants.TOOL_UNIT_CONVERTER)
        openTab(tabIndex = AppJourneyConstants.TAB_QUICK_TOOLS, workspaceTag = AppJourneyConstants.WORKSPACE_QUICK_TOOLS)
    }
}
