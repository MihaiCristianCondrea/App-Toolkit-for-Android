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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.settingChangeEvent

internal const val THEME_SCREEN_NAME: String = "Theme"
private const val THEME_SCREEN_CLASS: String = "ThemeSettingsScreen"

internal val THEME_SCREEN: TrackedScreen = TrackedScreen(
    name = THEME_SCREEN_NAME,
    className = THEME_SCREEN_CLASS,
)

/**
 * The `setting` key of the weather effect. The theme mode, AMOLED mode and palette use the shared
 * keys in `SettingsAnalytics.Settings`, as onboarding and display settings do.
 */
internal const val WEATHER_EFFECT_SETTING: String = "weather_effect"

/**
 * The `settings_change` event for [setting] changed to [value] on the Theme screen. A palette's
 * value is its static ID, such as `christmas`, or `dynamic_<variant>`.
 */
internal fun themeSettingEvent(setting: String, value: String): AnalyticsEvent =
    settingChangeEvent(screen = THEME_SCREEN_NAME, setting = setting, value = value)
