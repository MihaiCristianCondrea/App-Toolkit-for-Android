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

package com.mihaicristiancondrea.android.apps.apptoolkit.baselineprofile.constants

/** Targets and timeouts of the profiled journeys. */
internal object AppJourneyConstants {
    const val TARGET_PACKAGE = "com.d4rk.android.apps.apptoolkit"
    const val TAB_QUICK_TOOLS = 0
    const val TAB_MEASURE = 1
    const val TAB_PLAY = 2
    const val WORKSPACE_QUICK_TOOLS = "workspace_quick_tools"
    const val WORKSPACE_MEASURE = "workspace_measure"
    const val WORKSPACE_PLAY = "workspace_play"
    const val TOOL_BUBBLE_LEVEL = "bubble_level"
    const val TOOL_UNIT_CONVERTER = "unit_converter"
    const val TOOL_DECISION_WHEEL = "decision_wheel"
    const val TOOL_BELL = "bell"
    const val ACTION_OPEN_SYSTEM_COLOR =
        "com.mihaicristiancondrea.android.apps.apptoolkit.action.OPEN_SYSTEM_COLOR"
    const val ACTION_OPEN_MORE_APPS =
        "com.mihaicristiancondrea.android.apps.apptoolkit.action.OPEN_MORE_APPS"
    const val MATERIAL_COLORS_WIDGET_URI = "apptoolkit://system-color/A1/500"
    const val MORE_APPS_WIDGET_URI = "apptoolkit://more-apps"
    const val MAX_SCROLLS = 6
    const val STARTUP_TIMEOUT_MS = 15_000L
    const val UI_TIMEOUT_MS = 10_000L
    const val DRAWER_CLICK_TIMEOUT_MS = 2_000L

    /** How long a tool that moves on its own is watched for its frame times. */
    const val LIVE_TOOL_WATCH_MS = 3_000L
}
