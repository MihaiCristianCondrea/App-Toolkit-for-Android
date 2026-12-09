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

package com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.constants

/** Navigation constants owned by `:sample:app`. */
internal object AppNavigationConstants {
    /** The startup-page value of the Apps page that "More apps" in Quick Tools replaced. */
    const val LEGACY_APPS_ROUTE_ID: String = "apps_list"

    /** The `app_entry` entry point of a Paint Chips widget chip, which opens the Material Colors sheet. */
    const val PAINT_CHIPS_ENTRY_POINT: String = "paint_chips_widget"

    /** The `app_entry` entry point of the App Icons widget's arrow, which opens Quick Tools at More apps. */
    const val APP_ICONS_ENTRY_POINT: String = "app_icons_widget"
}
