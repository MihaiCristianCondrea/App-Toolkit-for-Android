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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class SettingsAnalyticsTest {

    @Test
    fun `a setting change names its screen, setting and value`() {
        val event = settingChangeEvent(screen = "Theme", setting = "palette", value = "christmas")

        assertEquals("settings_change", event.name)
        assertEquals(
            mapOf(
                "screen" to AnalyticsValue.Str("Theme"),
                "setting" to AnalyticsValue.Str("palette"),
                "setting_value" to AnalyticsValue.Str("christmas"),
            ),
            event.params,
        )
    }

    @Test
    fun `a switch reports true or false, never a parameter named value`() {
        val event = settingChangeEvent(screen = "DisplaySettings", setting = "dynamic_color", enabled = true)

        assertEquals(AnalyticsValue.Str("true"), event.params["setting_value"])
        assertEquals(false, event.params.containsKey("value"))
    }

    @Test
    fun `an external link names its screen and link`() {
        val event = externalLinkEvent(screen = "Privacy", link = SettingsAnalytics.Links.PRIVACY_POLICY)

        assertEquals("external_link_open", event.name)
        assertEquals(
            mapOf("screen" to AnalyticsValue.Str("Privacy"), "link" to AnalyticsValue.Str("privacy_policy")),
            event.params,
        )
    }

    @Test
    fun `theme modes and dynamic palettes have stable values`() {
        assertEquals("follow_system", SettingsAnalytics.themeModeValue(ThemeMode.FOLLOW_SYSTEM))
        assertEquals("light", SettingsAnalytics.themeModeValue(ThemeMode.LIGHT))
        assertEquals("dark", SettingsAnalytics.themeModeValue(ThemeMode.DARK))
        assertEquals("dynamic_3", SettingsAnalytics.dynamicPaletteValue(3))
    }
}
