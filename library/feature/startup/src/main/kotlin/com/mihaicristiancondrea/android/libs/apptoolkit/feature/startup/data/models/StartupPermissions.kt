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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

/**
 * Runtime permissions the host asks for at startup.
 *
 * Declare each permission in the app manifest. Include permissions that can be requested together.
 * Permissions that need a separate request or rationale belong in their feature's workflow.
 *
 * @param permissions Android permission names, in request order. Keep the first occurrence of
 * each name when the list contains duplicates.
 */
@Immutable
class StartupPermissions(permissions: List<String> = emptyList()) {

    /** Permissions declared by the host, in request order. */
    val permissions: ImmutableList<String> = permissions.distinct().toPersistentList()
}
