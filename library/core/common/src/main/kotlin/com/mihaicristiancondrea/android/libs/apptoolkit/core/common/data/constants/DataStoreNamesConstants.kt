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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode

/**
 * Persisted preference identifiers and stored theme-mode values. Keep these values stable to
 * preserve existing user settings.
 */
open class DataStoreNamesConstants {
    companion object {
        const val DATA_STORE_SETTINGS = "settings"
        const val DATA_STORE_STARTUP = "startup"
        const val DATA_STORE_THEME_MODE = "theme_mode"
        @Deprecated("Use ThemeMode.FOLLOW_SYSTEM.", ReplaceWith("ThemeMode.FOLLOW_SYSTEM", "com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode"))
        const val THEME_MODE_FOLLOW_SYSTEM = ThemeMode.FOLLOW_SYSTEM
        @Deprecated("Use ThemeMode.DARK.", ReplaceWith("ThemeMode.DARK", "com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode"))
        const val THEME_MODE_DARK = ThemeMode.DARK
        @Deprecated("Use ThemeMode.LIGHT.", ReplaceWith("ThemeMode.LIGHT", "com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode"))
        const val THEME_MODE_LIGHT = ThemeMode.LIGHT
        const val DATA_STORE_AMOLED_MODE = "amoled_mode"
        const val DATA_STORE_DYNAMIC_PALETTE_VARIANT = "data_store_dynamic_palette_variant"
        const val DATA_STORE_STATIC_PALETTE_ID = "data_store_static_palette_id"
        const val DATA_STORE_DYNAMIC_COLORS = "dynamic_colors"
        const val DATA_STORE_BOUNCY_BUTTONS = "bouncy_buttons"
        const val DATA_STORE_SHOW_BOTTOM_BAR_LABELS = "show_bottom_bar_labels"
        const val DATA_STORE_LANGUAGE = "language"
        const val DATA_STORE_USAGE_AND_DIAGNOSTICS = "usage_and_diagnostics"
        const val DATA_STORE_ANALYTICS_CONSENT = "consent_analytics"
        const val DATA_STORE_AD_STORAGE_CONSENT = "consent_ad_storage"
        const val DATA_STORE_AD_USER_DATA_CONSENT = "consent_ad_user_data"
        const val DATA_STORE_AD_PERSONALIZATION_CONSENT = "consent_ad_personalization"
        const val DATA_STORE_ADS = "ads"
        const val DATA_STORE_REDUCE_ADS = "reduce_ads"
        const val DATA_STORE_SESSION_COUNT = "session_count"
        const val DATA_STORE_REVIEW_PROMPTED = "review_prompted"
        const val DATA_STORE_STARTUP_PAGE = "startup_page"
        const val DATA_STORE_LAST_SEEN_VERSION = "last_seen_version"
        const val DATA_STORE_CACHED_CHANGELOG = "cached_changelog"
        const val DATA_STORE_SEASONAL_THEMES_UNLOCKED = "seasonal_themes_unlocked"
        /**
         * Stores the weather-effect choice separately from the retired snowfall switch; legacy
         * switch values are ignored.
         */
        const val DATA_STORE_SEASONAL_WEATHER_EFFECT = "seasonal_weather_effect"
        const val DATA_STORE_LAST_HOLIDAY_GREETING = "seasonal_last_holiday_greeting"
        const val DATA_STORE_HOLIDAY_THEME_SEASON = "seasonal_holiday_theme_season"
        const val DATA_STORE_HOLIDAY_PREVIOUS_PALETTE_ID = "seasonal_holiday_previous_palette_id"
        const val DATA_STORE_HOLIDAY_PREVIOUS_DYNAMIC_COLORS = "seasonal_holiday_previous_dynamic_colors"
        // Unlike its neighbors this key has no "seasonal_" prefix; stored values depend on it.
        const val DATA_STORE_HOLIDAY_PREVIOUS_THEME_MODE = "holiday_previous_theme_mode"
    }
}
