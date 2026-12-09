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

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    /**
     * Startup-critical journey only: cold launch to the first rendered Quick Tools workspace.
     * Kept as the sole `includeInStartupProfile = true` collector so DEX layout optimization stays
     * focused on classes required before the first meaningful frame.
     */
    @Test
    fun startup() = rule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = 10,
        stableIterations = 3,
        outputFilePrefix = "startup",
        includeInStartupProfile = true,
    ) {
        pressHome()
        startActivityAndWait()
        awaitCatalog()
    }

    /**
     * Post-startup workspace navigation, catalog scrolling, representative tool sheets, and
     * universal tool search across Quick Tools, Measure, and Play & Decide.
     */
    @Test
    fun workspaceAndSearchJourneys() = rule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = 6,
        stableIterations = 2,
        outputFilePrefix = "workspaces",
        includeInStartupProfile = false,
    ) {
        startActivityAndWait()
        awaitCatalog()
        scrollCatalog()
        openTab(tabIndex = TAB_MEASURE, workspaceTag = WORKSPACE_MEASURE)
        scrollWorkspace(workspaceTag = WORKSPACE_MEASURE, flings = 2)
        openAndCloseTool(workspaceTag = WORKSPACE_MEASURE, toolId = TOOL_UNIT_CONVERTER)
        openTab(tabIndex = TAB_PLAY, workspaceTag = WORKSPACE_PLAY)
        scrollWorkspace(workspaceTag = WORKSPACE_PLAY, flings = 2)
        openAndCloseTool(workspaceTag = WORKSPACE_PLAY, toolId = TOOL_DECISION_WHEEL)
        openAndCloseTool(workspaceTag = WORKSPACE_PLAY, toolId = TOOL_BELL)
        openTab(tabIndex = TAB_QUICK_TOOLS, workspaceTag = WORKSPACE_QUICK_TOOLS)
        searchAndOpenTool(query = "unit", expectedToolId = TOOL_UNIT_CONVERTER)
    }

    /**
     * Widget-to-app entry paths (the Material Colors sheet from Paint Chips and Quick Tools' More apps
     * section from App Icons) followed by navigation drawer traversal into Settings and Display.
     */
    @Test
    fun sheetsAndSettingsJourneys() = rule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = 6,
        stableIterations = 2,
        outputFilePrefix = "sheets",
        includeInStartupProfile = false,
    ) {
        openAndScrollMaterialColorsSheet()
        openMoreAppsFromWidgetLink()
        openSettingsAndDisplay()
    }
}
