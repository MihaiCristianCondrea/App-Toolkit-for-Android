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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.formatters

import android.content.Context
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetStrings

/** The widget's title and error text in the person's language. */
internal fun Context.appIconsWidgetStrings(): AppIconsWidgetStrings = AppIconsWidgetStrings(
    title = getString(R.string.widget_apps_title),
    errorMessage = getString(R.string.widget_apps_error_message),
    retryLabel = getString(R.string.widget_apps_error_retry),
)
