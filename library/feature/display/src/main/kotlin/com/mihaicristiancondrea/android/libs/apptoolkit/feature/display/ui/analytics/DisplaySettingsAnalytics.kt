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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.settingChangeEvent

internal const val DISPLAY_SETTINGS_SCREEN_NAME: String = "DisplaySettings"

internal val DISPLAY_SETTINGS_SCREEN: TrackedScreen = TrackedScreen(
    name = DISPLAY_SETTINGS_SCREEN_NAME,
    className = "DisplaySettingsScreen",
)

/**
 * The display settings' own `setting` keys. The theme mode, dynamic colour, language and startup
 * page use the shared keys in `SettingsAnalytics.Settings`, as every screen that changes them does.
 */
internal object DisplaySettingsAnalytics {
    const val BOUNCY_BUTTONS: String = "bouncy_buttons"
    const val BOTTOM_BAR_LABELS: String = "bottom_bar_labels"
}

/** The `settings_change` event for [setting] changed to [value] on Display settings. */
internal fun displaySettingEvent(setting: String, value: String): AnalyticsEvent =
    settingChangeEvent(screen = DISPLAY_SETTINGS_SCREEN_NAME, setting = setting, value = value)

/** The `settings_change` event for [setting] switched on or off on Display settings. */
internal fun displaySettingEvent(setting: String, enabled: Boolean): AnalyticsEvent =
    settingChangeEvent(screen = DISPLAY_SETTINGS_SCREEN_NAME, setting = setting, enabled = enabled)
