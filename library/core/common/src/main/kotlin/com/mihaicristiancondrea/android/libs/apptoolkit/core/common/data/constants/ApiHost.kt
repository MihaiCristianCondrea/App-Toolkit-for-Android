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

/**
 * Canonical public routes for the Android App Metadata API.
 *
 * Runtime clients must use the public `/api/v1` surface, built by `appsUrl`, `appDetailsUrl` and
 * `appChangelogUrl` in `data.transformers`. The `/admin/api` routes are reserved for catalog
 * management and may expose unpublished applications. See the live contract at
 * [Swagger](https://android-apps-metadata-backend.mihaicristiancondrea.workers.dev/docs) or
 * [OpenAPI](https://android-apps-metadata-backend.mihaicristiancondrea.workers.dev/openapi.json).
 */
object ApiHost {
    const val BASE_URL: String =
        "https://android-apps-metadata-backend.mihaicristiancondrea.workers.dev"
    const val APPS_PATH: String = "api/v1/apps"
}
