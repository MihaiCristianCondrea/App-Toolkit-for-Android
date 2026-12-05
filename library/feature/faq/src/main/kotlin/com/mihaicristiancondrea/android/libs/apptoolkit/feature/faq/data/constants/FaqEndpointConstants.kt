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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.constants

/** Endpoint configuration for the versioned FAQ catalog. */
object FaqEndpointConstants {
    /** Base URL shared by the debug and release catalog paths. */
    const val FAQ_BASE_URL: String =
        "https://mihaicristiancondrea.github.io/com.d4rk.apis/api/faq/v1"

    /** Catalog path segment that debug builds read. */
    const val DEBUG_ENVIRONMENT: String = "debug"

    /** Catalog path segment that release builds read. */
    const val RELEASE_ENVIRONMENT: String = "release"

    /** File name of the catalog inside each environment's path. */
    const val CATALOG_FILE_NAME: String = "catalog.json"
}
