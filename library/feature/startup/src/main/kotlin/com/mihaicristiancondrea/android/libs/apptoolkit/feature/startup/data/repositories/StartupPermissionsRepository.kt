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
package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.repositories

/** The startup permissions the app can still ask for. */
interface StartupPermissionsRepository {

    /**
     * Returns the configured startup permissions that a permission dialog can still request, in
     * request order: declared in the manifest, not granted, and runtime permissions on this
     * device. Main-safe.
     */
    suspend fun requestablePermissions(): List<String>
}
