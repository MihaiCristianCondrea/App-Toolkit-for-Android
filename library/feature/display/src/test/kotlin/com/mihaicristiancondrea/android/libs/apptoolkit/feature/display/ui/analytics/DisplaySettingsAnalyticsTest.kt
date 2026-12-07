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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.SettingsAnalytics
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class DisplaySettingsAnalyticsTest {

    @Test
    fun `screen identity uses DisplaySettings and DisplaySettingsScreen`() {
        assertEquals(expected = "DisplaySettings", actual = DISPLAY_SETTINGS_SCREEN.name)
        assertEquals(expected = "DisplaySettingsScreen", actual = DISPLAY_SETTINGS_SCREEN.className)
    }

    @Test
    fun `a display change is a settings_change on Display settings`() {
        val event = displaySettingEvent(setting = SettingsAnalytics.Settings.STARTUP_PAGE, value = "toolkit_play")

        assertEquals(expected = SettingsAnalytics.Events.SETTING_CHANGE, actual = event.name)
        assertEquals(
            expected = mapOf(
                SettingsAnalytics.Params.SCREEN to AnalyticsValue.Str(value = "DisplaySettings"),
                SettingsAnalytics.Params.SETTING to AnalyticsValue.Str(value = "startup_page"),
                SettingsAnalytics.Params.SETTING_VALUE to AnalyticsValue.Str(value = "toolkit_play"),
            ),
            actual = event.params,
        )
    }

    @Test
    fun `a switch reports true or false`() {
        val event = displaySettingEvent(setting = DisplaySettingsAnalytics.BOUNCY_BUTTONS, enabled = false)

        assertEquals(expected = AnalyticsValue.Str(value = "false"), actual = event.params[SettingsAnalytics.Params.SETTING_VALUE])
    }
}
