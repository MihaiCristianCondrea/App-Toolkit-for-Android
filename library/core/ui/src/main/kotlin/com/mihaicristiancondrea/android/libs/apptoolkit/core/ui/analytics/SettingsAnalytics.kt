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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData

/**
 * The Toolkit's shared GA4 vocabulary for settings and customization, so every screen that changes
 * a setting or leaves the app for a link reports it the same way, and one set of custom dimensions
 * (`screen`, `setting`, `setting_value`, `link`) covers every screen and every app.
 *
 * Opening another page of the app is not reported here: the page's own `screen_view` already says
 * it was opened.
 */
object SettingsAnalytics {
    object Events {
        /**
         * A person changed a stored setting: a switch, a choice, the theme, a palette, the language.
         * Reported once the change is made, with the value it was changed to.
         */
        const val SETTING_CHANGE: String = "settings_change"

        /** A person left the app for a link: a policy, the store listing, the beta program. */
        const val LINK_OPEN: String = "external_link_open"
    }

    object Params {
        /** The `TrackedScreen` name of the screen the change or link is on. */
        const val SCREEN: String = "screen"

        /** A stable key for the setting, such as [Settings.THEME_MODE]. */
        const val SETTING: String = "setting"

        /**
         * The value the setting was changed to: `true` or `false` for a switch, otherwise a stable
         * identifier, never a translated label. Not named `value`, which GA4 reads as an amount of money.
         */
        const val SETTING_VALUE: String = "setting_value"

        /** A stable key for the link, such as [Links.PRIVACY_POLICY]. */
        const val LINK: String = "link"
    }

    /** Setting keys more than one Toolkit screen changes, so they report under one key. */
    object Settings {
        const val THEME_MODE: String = "theme_mode"
        const val AMOLED_MODE: String = "amoled_mode"
        const val DYNAMIC_COLOR: String = "dynamic_color"
        const val PALETTE: String = "palette"
        const val LANGUAGE: String = "app_language"
        const val STARTUP_PAGE: String = "startup_page"
    }

    /** Link keys more than one Toolkit screen opens. */
    object Links {
        const val PRIVACY_POLICY: String = "privacy_policy"
        const val TERMS_OF_SERVICE: String = "terms_of_service"
        const val PLAY_STORE: String = "play_store"
        const val BETA_PROGRAM: String = "beta_program"
    }

    /** The `setting_value` of a [ThemeMode]: `follow_system`, `light` or `dark`. */
    fun themeModeValue(mode: ThemeMode): String = when (mode) {
        ThemeMode.FOLLOW_SYSTEM -> "follow_system"
        ThemeMode.LIGHT -> "light"
        ThemeMode.DARK -> "dark"
    }

    /** The `setting_value` of a dynamic palette variant, such as `dynamic_2`. */
    fun dynamicPaletteValue(variant: Int): String = "dynamic_$variant"
}

/** The `settings_change` event for [setting] on [screen], changed to [value]. */
fun settingChangeEvent(screen: String, setting: String, value: String): AnalyticsEvent = AnalyticsEvent(
    name = SettingsAnalytics.Events.SETTING_CHANGE,
    params = mapOf(
        SettingsAnalytics.Params.SCREEN to AnalyticsValue.Str(screen),
        SettingsAnalytics.Params.SETTING to AnalyticsValue.Str(setting),
        SettingsAnalytics.Params.SETTING_VALUE to AnalyticsValue.Str(value),
    ),
)

/** The `settings_change` event for switching [setting] on [screen] on or off. */
fun settingChangeEvent(screen: String, setting: String, enabled: Boolean): AnalyticsEvent =
    settingChangeEvent(screen = screen, setting = setting, value = enabled.toString())

/** Reports that [setting] on [screen] was changed to [value]. */
fun AnalyticsReporter.logSettingChange(screen: String, setting: String, value: String) {
    logEvent(settingChangeEvent(screen = screen, setting = setting, value = value))
}

/** Reports that [setting] on [screen] was switched on or off. */
fun AnalyticsReporter.logSettingChange(screen: String, setting: String, enabled: Boolean) {
    logEvent(settingChangeEvent(screen = screen, setting = setting, enabled = enabled))
}

/** The `external_link_open` event for [link] on [screen], for a component's `ga4Event`. */
fun externalLinkEvent(screen: String, link: String): Ga4EventData = Ga4EventData(
    name = SettingsAnalytics.Events.LINK_OPEN,
    params = mapOf(
        SettingsAnalytics.Params.SCREEN to AnalyticsValue.Str(screen),
        SettingsAnalytics.Params.LINK to AnalyticsValue.Str(link),
    ),
)

/** Reports that [link] on [screen] was opened outside the app. */
fun AnalyticsReporter.logExternalLink(screen: String, link: String) {
    logEvent(externalLinkEvent(screen = screen, link = link).toAnalyticsEvent())
}
