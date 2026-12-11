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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.diagnostics.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.SettingsAnalytics
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UsageAndDiagnosticsAnalyticsTest {

    @Test
    fun `screen identity uses UsageAndDiagnostics and UsageAndDiagnosticsScreen`() {
        assertEquals(expected = "UsageAndDiagnostics", actual = USAGE_DIAGNOSTICS_SCREEN.name)
        assertEquals(expected = "UsageAndDiagnosticsScreen", actual = USAGE_DIAGNOSTICS_SCREEN.className)
    }

    @Test
    fun `turning usage and diagnostics on is a settings_change`() {
        val event = diagnosticsToggleEvent(enabled = true)!!

        assertEquals(expected = SettingsAnalytics.Events.SETTING_CHANGE, actual = event.name)
        assertEquals(
            expected = mapOf(
                SettingsAnalytics.Params.SCREEN to AnalyticsValue.Str(value = USAGE_DIAGNOSTICS_SCREEN_NAME),
                SettingsAnalytics.Params.SETTING to AnalyticsValue.Str(value = UsageAndDiagnosticsPreferenceKeys.USAGE_AND_DIAGNOSTICS),
                SettingsAnalytics.Params.SETTING_VALUE to AnalyticsValue.Str(value = "true"),
            ),
            actual = event.params,
        )
    }

    @Test
    fun `turning usage and diagnostics off reports nothing`() {
        assertNull(diagnosticsToggleEvent(enabled = false))
    }
}
