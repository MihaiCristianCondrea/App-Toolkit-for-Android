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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.local

import android.content.Context
import android.provider.Settings
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.constants.TestLabConstants

/**
 * Reads the `firebase.test.lab` system setting, which Firebase Test Lab sets to `"true"` on its
 * devices, the pre-launch report's included. A device where the setting cannot be read is not
 * treated as a test device.
 */
class SettingsTestLabLocalDataSource(private val context: Context) : TestLabLocalDataSource {
    override val isTestLabDevice: Boolean by lazy {
        runCatching { Settings.System.getString(context.contentResolver, TestLabConstants.TEST_LAB_SETTING) }
            .getOrNull() == "true"
    }
}
