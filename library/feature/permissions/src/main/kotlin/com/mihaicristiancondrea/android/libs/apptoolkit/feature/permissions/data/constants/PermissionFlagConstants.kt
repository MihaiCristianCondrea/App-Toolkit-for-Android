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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.constants

import android.content.pm.PackageInfo

/** Bits of [PackageInfo.requestedPermissionsFlags]. */
internal object PermissionFlagConstants {
    /**
     * Android added the permission itself; the app's manifest doesn't declare it. This is the value
     * of `PackageInfo.REQUESTED_PERMISSION_IMPLICIT`, which is public only since API 34. A version
     * that doesn't report it leaves the bit unset.
     */
    const val REQUESTED_IMPLICITLY: Int = 0x00000004
}
