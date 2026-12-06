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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.formatters

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.showcase.AppShowcaseLabels
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.showcase.appShowcaseLabels

/** The "More apps" section's words for the library's app showcase, in the person's language. */
@Composable
internal fun moreAppsLabels(): AppShowcaseLabels {
    val storeDescription = stringResource(R.string.more_apps_details_action_description)
    val openDescription = stringResource(R.string.more_apps_open_action_description)
    return appShowcaseLabels(
        title = stringResource(R.string.more_apps_title),
        viewAll = stringResource(R.string.more_apps_view_all),
        viewAllDescription = stringResource(R.string.more_apps_view_all_description),
        store = stringResource(R.string.more_apps_open_details),
        open = stringResource(R.string.more_apps_open),
        empty = stringResource(R.string.more_apps_empty),
        failed = stringResource(R.string.error_failed_to_load_apps),
        storeActionDescription = { name -> storeDescription.format(name) },
        openActionDescription = { name -> openDescription.format(name) },
    )
}
