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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.constants

/** Sources and link names of the More apps section. */
internal object MoreAppsSectionConstants {
    /** Where the details sheet's own actions are reported from, as the former apps page reported them. */
    const val APP_DETAILS_INTERACTION_SOURCE: String = "app_details"

    /** The `link` key of "View all", which opens the developer's page on Google Play. */
    const val DEVELOPER_PAGE_LINK: String = "developer_page"

    /** Sentinel so the initial availability value is always reported on first composition. */
    val UNSET_AVAILABILITY: Any = Any()
}
