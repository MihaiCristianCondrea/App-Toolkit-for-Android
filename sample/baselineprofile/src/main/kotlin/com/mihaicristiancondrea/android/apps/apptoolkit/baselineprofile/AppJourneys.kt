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

import android.content.Intent
import android.net.Uri
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import com.mihaicristiancondrea.android.apps.apptoolkit.baselineprofile.constants.AppJourneyConstants

private val CloseSheet = By.res("tool_sheet_close")

/**
 * Waits until onboarding is complete and the Quick Tools workspace has rendered its initial catalog
 * cards. Consent and onboarding must already be completed so they stay outside measured startup.
 */
internal fun MacrobenchmarkScope.awaitCatalog() {
    check(device.wait(Until.hasObject(By.res(AppJourneyConstants.WORKSPACE_QUICK_TOOLS)), AppJourneyConstants.STARTUP_TIMEOUT_MS)) {
        "Complete onboarding and select Quick Tools as the start page before running performance tests."
    }
    check(device.wait(Until.hasObject(By.res("tool_card_compass")), AppJourneyConstants.STARTUP_TIMEOUT_MS)) {
        "Clear the tool search and open Quick Tools on its first section before running performance tests."
    }
}

private fun MacrobenchmarkScope.findWorkspace(workspaceTag: String) =
    checkNotNull(device.wait(Until.findObject(By.res(workspaceTag)), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Workspace $workspaceTag is not visible."
    }.apply {
        setGestureMargin(device.displayWidth / 5)
    }

/** Scrolls the scrollable workspace identified by [workspaceTag] down and back up. */
internal fun MacrobenchmarkScope.scrollWorkspace(workspaceTag: String, flings: Int = 3) {
    device.waitForIdle()
    repeat(flings) { findWorkspace(workspaceTag).fling(Direction.DOWN) }
    repeat(flings) { findWorkspace(workspaceTag).fling(Direction.UP) }
    device.waitForIdle()
}

/** Scrolls the Quick Tools catalog down and back up. */
internal fun MacrobenchmarkScope.scrollCatalog() {
    scrollWorkspace(workspaceTag = AppJourneyConstants.WORKSPACE_QUICK_TOOLS, flings = 3)
}

/**
 * Selects the navigation tab at [tabIndex] and waits for [workspaceTag] to appear.
 *
 * The bottom bar hides on downward scroll; an upward scroll reveals it.
 */
internal fun MacrobenchmarkScope.openTab(tabIndex: Int, workspaceTag: String) {
    val tabSelector = By.res("shell_tab_$tabIndex")
    var tab = device.findObject(tabSelector)
    if (tab == null || tab.visibleBounds.height() <= 0 || tab.visibleBounds.top >= device.displayHeight) {
        device.findObject(By.scrollable(true))?.apply {
            setGestureMargin(device.displayWidth / 5)
            scroll(Direction.UP, 0.6f)
        }
        device.waitForIdle()
        tab = device.wait(Until.findObject(tabSelector), AppJourneyConstants.UI_TIMEOUT_MS)
    }
    checkNotNull(tab) { "No navigation tab at index $tabIndex." }.click()
    check(device.wait(Until.hasObject(By.res(workspaceTag)), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Workspace $workspaceTag did not appear after selecting tab $tabIndex."
    }
    device.waitForIdle()
}

/**
 * Opens the tool card identified by [toolId] within [workspaceTag], scrolling down if off screen,
 * waits for its sheet to appear, and uses the sheet's close control.
 */
internal fun MacrobenchmarkScope.openAndCloseTool(workspaceTag: String, toolId: String) {
    openTool(workspaceTag = workspaceTag, toolId = toolId)
    device.waitForIdle()
    closeTool(toolId = toolId)
}

/** Closes the open sheet of [toolId] with its close control. */
internal fun MacrobenchmarkScope.closeTool(toolId: String) {
    checkNotNull(device.findObject(CloseSheet)) { "The tool sheet close control disappeared." }.click()
    check(device.wait(Until.gone(CloseSheet), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "The $toolId sheet did not close."
    }
}

/**
 * Opens the tool card identified by [toolId] within [workspaceTag], scrolling down if off screen,
 * and waits for its sheet to appear.
 */
internal fun MacrobenchmarkScope.openTool(workspaceTag: String, toolId: String) {
    val cardSelector = By.res("tool_card_$toolId")
    var card = device.findObject(cardSelector)
    var scrolls = 0
    while ((card == null) && (scrolls < AppJourneyConstants.MAX_SCROLLS)) {
        findWorkspace(workspaceTag).scroll(Direction.DOWN, 0.8f)
        card = device.findObject(cardSelector)
        scrolls++
    }
    checkNotNull(card) { "No tool card found for $toolId in $workspaceTag." }.click()
    check(device.wait(Until.hasObject(CloseSheet), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "The $toolId sheet did not open."
    }
}

/**
 * Exercises universal tool search in the top app bar by typing [query], opening the matching
 * [expectedToolId] sheet, dismissing it, and clearing the search query.
 *
 * Requires English UI when using English queries such as `"unit"`.
 */
internal fun MacrobenchmarkScope.searchAndOpenTool(query: String, expectedToolId: String) {
    val searchField = checkNotNull(device.wait(Until.findObject(By.res("shell_search_field")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "No top bar search field found."
    }
    searchField.click()
    device.waitForIdle()
    searchField.text = query
    device.waitForIdle()
    val result = checkNotNull(
        device.wait(Until.findObject(By.res("search_result_$expectedToolId")), AppJourneyConstants.UI_TIMEOUT_MS),
    ) {
        "Universal search for \"$query\" did not return $expectedToolId."
    }
    result.click()
    check(device.wait(Until.hasObject(CloseSheet), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Search result sheet for $expectedToolId did not open."
    }
    device.waitForIdle()
    checkNotNull(device.findObject(CloseSheet)) { "The tool sheet close control disappeared." }.click()
    check(device.wait(Until.gone(CloseSheet), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Search result sheet for $expectedToolId did not close."
    }
    val clearButton = checkNotNull(device.wait(Until.findObject(By.res("shell_search_clear")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "No clear search button found."
    }
    clearButton.click()
    check(device.wait(Until.hasObject(By.res(AppJourneyConstants.WORKSPACE_QUICK_TOOLS)), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Clearing search did not restore Quick Tools."
    }
    device.waitForIdle()
}

/**
 * Opens the Material Colors bottom sheet through the Paint Chips widget deep-link contract,
 * scrolls the palette list, and dismisses the sheet.
 */
internal fun MacrobenchmarkScope.openAndScrollMaterialColorsSheet() {
    val intent = Intent(AppJourneyConstants.ACTION_OPEN_SYSTEM_COLOR, Uri.parse(AppJourneyConstants.MATERIAL_COLORS_WIDGET_URI))
        .setPackage(AppJourneyConstants.TARGET_PACKAGE)
    startActivityAndWait(intent)
    check(device.wait(Until.hasObject(By.res("material_colors_sheet")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Material Colors sheet did not open from widget link."
    }
    val paletteList = checkNotNull(device.wait(Until.findObject(By.res("material_colors_list")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Material Colors palette list is not visible."
    }
    paletteList.setGestureMargin(device.displayWidth / 5)
    paletteList.scroll(Direction.DOWN, 0.8f)
    paletteList.scroll(Direction.UP, 0.8f)
    device.waitForIdle()
    checkNotNull(device.findObject(CloseSheet)) { "The Material Colors close control is missing." }.click()
    check(device.wait(Until.gone(By.res("material_colors_sheet")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Material Colors sheet did not close."
    }
}

/**
 * Opens Quick Tools through the App Icons widget's arrow link, which scrolls the workspace to its
 * More apps section.
 */
internal fun MacrobenchmarkScope.openMoreAppsFromWidgetLink() {
    val intent = Intent(AppJourneyConstants.ACTION_OPEN_MORE_APPS, Uri.parse(AppJourneyConstants.MORE_APPS_WIDGET_URI))
        .setPackage(AppJourneyConstants.TARGET_PACKAGE)
    startActivityAndWait(intent)
    check(device.wait(Until.hasObject(By.res(AppJourneyConstants.WORKSPACE_QUICK_TOOLS)), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Quick Tools did not open from the widget link."
    }
    check(device.wait(Until.hasObject(By.text("More apps")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "The widget link did not scroll Quick Tools to More apps."
    }
    device.waitForIdle()
}

/**
 * Opens Settings from the navigation drawer, then the Display page, and returns to Quick Tools.
 *
 * Wait for the modal drawer slide animation to settle before reading entry bounds.
 *
 * Material 3's drawer spring can still be settling its sub-pixel tail when waitForIdle() returns,
 * causing anchoredDraggable to absorb the first tap.
 */
internal fun MacrobenchmarkScope.openSettingsAndDisplay() {
    val menuSelector = By.res("shell_nav_menu")
    var menu = device.findObject(menuSelector)
    if (menu == null || menu.visibleBounds.height() <= 0 || menu.visibleBounds.bottom <= 0) {
        device.findObject(By.scrollable(true))?.apply {
            setGestureMargin(device.displayWidth / 5)
            scroll(Direction.UP, 0.6f)
        }
        device.waitForIdle()
        menu = device.wait(Until.findObject(menuSelector), AppJourneyConstants.UI_TIMEOUT_MS)
    }
    checkNotNull(menu) { "No navigation menu button." }.click()
    device.waitForIdle()
    val settingsEntry = checkNotNull(device.wait(Until.findObject(By.res("shell_drawer_settings")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "The navigation drawer has no Settings entry."
    }
    settingsEntry.click()
    if (!device.wait(Until.hasObject(By.res("settings_list")), AppJourneyConstants.DRAWER_CLICK_TIMEOUT_MS)) {
        device.findObject(By.res("shell_drawer_settings"))?.click()
    }
    device.waitForIdle()
    check(device.wait(Until.hasObject(By.res("settings_list")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Settings screen did not open."
    }
    checkNotNull(device.wait(Until.findObject(By.res("settings_item_display")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Settings has no Display entry."
    }.click()
    check(device.wait(Until.hasObject(By.res("settings_display_list")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Display settings screen did not open."
    }
    device.waitForIdle()
    device.pressBack()
    check(device.wait(Until.hasObject(By.res("settings_list")), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Back from Display did not return to Settings."
    }
    device.pressBack()
    check(device.wait(Until.hasObject(By.res(AppJourneyConstants.WORKSPACE_QUICK_TOOLS)), AppJourneyConstants.UI_TIMEOUT_MS)) {
        "Back from Settings did not return to Quick Tools."
    }
    device.waitForIdle()
}
