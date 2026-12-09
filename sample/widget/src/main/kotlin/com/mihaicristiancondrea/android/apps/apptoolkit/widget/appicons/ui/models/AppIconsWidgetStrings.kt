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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models

import androidx.compose.runtime.Immutable

/**
 * The widget's localized text, resolved once from [android.content.Context] before rendering.
 */
@Immutable
internal data class AppIconsWidgetStrings(
    val headerTitle: String,
    val openMoreAppsDescription: String,
    val refreshLabel: String,
    val loadingMessage: String,
    val emptyMessage: String,
    val errorMessage: String,
    val retryLabel: String,
    val installedDescriptionFormat: String,
) {
    fun tileDescription(appName: String, isInstalled: Boolean): String =
        if (isInstalled) {
            String.format(installedDescriptionFormat, appName)
        } else {
            appName
        }
}
