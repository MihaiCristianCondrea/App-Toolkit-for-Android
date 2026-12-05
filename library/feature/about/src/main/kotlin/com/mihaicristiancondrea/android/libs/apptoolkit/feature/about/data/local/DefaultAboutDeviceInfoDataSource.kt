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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.local

import android.content.Context
import android.os.Build
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.BuildInfoRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.formatters.formatAboutDeviceReport

/**
 * Default [AboutDeviceInfoDataSource] that reports the manufacturer, model, Android version, API
 * level, supported ABIs and build type of the running device.
 *
 * The build type comes from [buildInfoRepository], which describes the host application and not
 * this library module. A host that wants a different report binds its own
 * [AboutDeviceInfoDataSource] after the Toolkit modules, and that binding replaces this one.
 */
class DefaultAboutDeviceInfoDataSource(
    private val context: Context,
    private val buildInfoRepository: BuildInfoRepository,
) : AboutDeviceInfoDataSource {
    override val deviceInfo: String
        get() = formatAboutDeviceReport(
            context = context,
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            androidVersion = Build.VERSION.RELEASE,
            apiLevel = Build.VERSION.SDK_INT,
            supportedAbis = Build.SUPPORTED_ABIS,
            isDebugBuild = buildInfoRepository.isDebugBuild,
        )
}
