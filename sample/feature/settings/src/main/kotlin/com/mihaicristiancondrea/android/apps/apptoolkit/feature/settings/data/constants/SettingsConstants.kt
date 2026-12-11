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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.data.constants

/**
 * The keys of the sample's settings rows, for analytics, as list item keys and to match each row
 * to its style, and the keys of the actions the rows run.
 */
object SettingsConstants {
    const val KEY_SETTINGS_NOTIFICATION: String = "notifications"
    const val KEY_SETTINGS_DISPLAY: String = "display"
    const val KEY_SETTINGS_SECURITY_AND_PRIVACY: String = "security_and_privacy"
    const val KEY_SETTINGS_ADVANCED: String = "advanced"
    const val KEY_SETTINGS_ABOUT: String = "about"
    const val ACTION_OPEN_NOTIFICATION_SETTINGS: String = "open_notification_settings"
}
