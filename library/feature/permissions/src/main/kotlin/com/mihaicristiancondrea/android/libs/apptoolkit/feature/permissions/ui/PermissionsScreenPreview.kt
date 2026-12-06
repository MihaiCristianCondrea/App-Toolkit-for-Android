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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import android.Manifest
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.domain.models.Permission
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.mappers.toPermissionSettingsConfig

@Preview(showBackground = true)
@Composable
private fun PermissionsScreenContentPreview() {
    MaterialTheme {
        PermissionsScreenContent(
            paddingValues = PaddingValues(),
            settingsConfig = listOf(
                Permission(name = Manifest.permission.INTERNET, protection = Permission.Protection.Normal),
                Permission(name = Manifest.permission.POST_NOTIFICATIONS, protection = Permission.Protection.Runtime),
                Permission(name = "example.app.permission.SYNC", protection = Permission.Protection.Other),
            ).toPermissionSettingsConfig(),
        )
    }
}
