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

package com.mihaicristiancondrea.android.apps.apptoolkit.ui.constants

/** Intent actions that open the app. */
internal object AppIntentActions {
    /**
     * The launcher shortcut's action: it opens the settings page.
     *
     * Keep the intent attributes in `res/xml/shortcuts.xml` as literal strings. Static shortcut
     * intents do not support string resource references: Android can register a resource ID as
     * the target package instead of the application ID, causing the launcher to report that the
     * app is not installed.
     */
    const val ACTION_OPEN_SETTINGS: String = "com.d4rk.android.apps.apptoolkit.action.OPEN_SETTINGS"
}
