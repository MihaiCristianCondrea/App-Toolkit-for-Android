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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.settingChangeEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData

internal const val USAGE_DIAGNOSTICS_SCREEN_NAME: String = "UsageAndDiagnostics"

internal val USAGE_DIAGNOSTICS_SCREEN: TrackedScreen = TrackedScreen(
    name = USAGE_DIAGNOSTICS_SCREEN_NAME,
    className = "UsageAndDiagnosticsScreen",
)

/**
 * The `settings_change` event for turning usage and diagnostics on, or null when it is turned off:
 * reporting the moment someone turns analytics off would send one more event against their choice.
 * The consent switches report nothing, for the same reason.
 */
internal fun diagnosticsToggleEvent(enabled: Boolean): Ga4EventData? =
    if (enabled) {
        val event = settingChangeEvent(
            screen = USAGE_DIAGNOSTICS_SCREEN_NAME,
            setting = UsageAndDiagnosticsPreferenceKeys.USAGE_AND_DIAGNOSTICS,
            enabled = true,
        )
        Ga4EventData(name = event.name, params = event.params)
    } else {
        null
    }
