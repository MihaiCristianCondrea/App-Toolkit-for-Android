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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.SettingsAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.models.DeveloperOption
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeveloperAnalyticsTest {

    private fun valueOf(option: DeveloperOption, value: Any): AnalyticsValue? =
        developerOptionSavedEvent(option = option, value = value).params[SettingsAnalytics.Params.SETTING_VALUE]

    @Test
    fun `a saved option is a settings_change with its key and value`() {
        val event = developerOptionSavedEvent(option = DeveloperOption.Layout, value = Thread.State.RUNNABLE)

        assertEquals(SettingsAnalytics.Events.SETTING_CHANGE, event.name)
        assertEquals(
            mapOf(
                SettingsAnalytics.Params.SCREEN to AnalyticsValue.Str(value = DEVELOPER_OPTIONS_SCREEN.name),
                SettingsAnalytics.Params.SETTING to AnalyticsValue.Str(value = "layout"),
                SettingsAnalytics.Params.SETTING_VALUE to AnalyticsValue.Str(value = "runnable"),
            ),
            event.params,
        )
    }

    @Test
    fun `switches and numbers report themselves, anything else reports custom`() {
        assertEquals(AnalyticsValue.Str("true"), valueOf(DeveloperOption.ContentWidth, true))
        assertEquals(AnalyticsValue.Str("2"), valueOf(DeveloperOption.StartOverride, 2))
        assertEquals(AnalyticsValue.Str("custom"), valueOf(DeveloperOption.Layout, "typed text"))
    }

    @Test
    fun `reset is a settings_change of every option to reset`() {
        val event = developerOptionsResetEvent()

        assertEquals(SettingsAnalytics.Events.SETTING_CHANGE, event.name)
        assertEquals(AnalyticsValue.Str("developer_options"), event.params[SettingsAnalytics.Params.SETTING])
        assertEquals(AnalyticsValue.Str("reset"), event.params[SettingsAnalytics.Params.SETTING_VALUE])
    }

    @Test
    fun `every developer option maps to a unique non-blank preference key`() {
        val keys = DeveloperOption.entries.map { option -> developerOptionKey(option = option) }

        assertTrue(keys.all { it.isNotBlank() })
        assertEquals(DeveloperOption.entries.size, keys.toSet().size)
    }
}
