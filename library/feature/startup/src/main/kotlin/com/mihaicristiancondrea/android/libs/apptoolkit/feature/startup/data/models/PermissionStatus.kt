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

/**
 * How the platform treats one permission for this app.
 *
 * @property name The Android permission name.
 * @property isDeclared The app manifest requests the permission.
 * @property isGranted The app holds the permission.
 * @property isRuntime The permission is a runtime (dangerous) permission on this device, so a
 * permission dialog can request it. False when the device does not define the permission.
 */
data class PermissionStatus(
    val name: String,
    val isDeclared: Boolean,
    val isGranted: Boolean,
    val isRuntime: Boolean,
)
