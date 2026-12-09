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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.analytics

import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.MeasureScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.QuickToolsScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.constants.AppNavigationConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.StartupScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.ShellAnalytics
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MainAnalyticsTest {

    @Test
    fun `the start workspace is named as tool_used names the workspaces`() {
        assertEquals("quick_tools", startWorkspaceOf(QuickToolsScreen))
        assertEquals("measure", startWorkspaceOf(MeasureScreen))
        assertEquals("play", startWorkspaceOf(PlayScreen))
    }

    @Test
    fun `the start screens before onboarding are not a choice of workspace`() {
        assertNull(startWorkspaceOf(StartupScreen))
    }

    @Test
    fun `paint chips app entry event reports the paint_chips_widget entry point`() {
        val event = paintChipsAppEntryEvent()

        assertEquals(ShellAnalytics.Events.APP_ENTRY, event.name)
        assertEquals(
            mapOf(
                ShellAnalytics.Params.ENTRY_POINT to AnalyticsValue.Str(
                    AppNavigationConstants.PAINT_CHIPS_ENTRY_POINT,
                ),
            ),
            event.params,
        )
    }

    @Test
    fun `app icons app entry event reports the app_icons_widget entry point`() {
        val event = appIconsAppEntryEvent()

        assertEquals(ShellAnalytics.Events.APP_ENTRY, event.name)
        assertEquals(
            mapOf(
                ShellAnalytics.Params.ENTRY_POINT to AnalyticsValue.Str(
                    AppNavigationConstants.APP_ICONS_ENTRY_POINT,
                ),
            ),
            event.params,
        )
    }
}
