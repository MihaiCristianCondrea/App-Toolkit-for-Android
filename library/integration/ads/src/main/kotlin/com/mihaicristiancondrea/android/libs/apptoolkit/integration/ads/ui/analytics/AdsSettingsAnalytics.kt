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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.settingChangeEvent

internal const val ADS_SETTINGS_SCREEN_NAME: String = "AdsSettings"
private const val ADS_SETTINGS_SCREEN_CLASS: String = "AdsSettingsScreen"

internal val ADS_SETTINGS_SCREEN: TrackedScreen = TrackedScreen(
    name = ADS_SETTINGS_SCREEN_NAME,
    className = ADS_SETTINGS_SCREEN_CLASS,
)

/**
 * The `settings_change` event for the ads switch [preferenceKey] (`display_ads` or `reduce_ads`)
 * turned on or off. Opening the privacy form is not reported: it is a consent choice, and the ad
 * SDK records its own impressions and clicks, so nothing else here is either.
 */
internal fun adsToggleEvent(enabled: Boolean, preferenceKey: String): AnalyticsEvent =
    settingChangeEvent(screen = ADS_SETTINGS_SCREEN_NAME, setting = preferenceKey, enabled = enabled)
