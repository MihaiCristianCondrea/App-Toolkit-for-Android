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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.BuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.DeviceInfoRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.models.AboutInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.gms.data.repositories.GooglePlayServicesRepository

/**
 * Combines host build information, the Android device details and the installed Play services version.
 *
 * @param toolkitVersion The published Toolkit version displayed by About.
 */
class DefaultAboutRepository(
    private val deviceInfoRepository: DeviceInfoRepository,
    private val buildInfo: BuildInfo,
    private val diagnostics: DiagnosticsReporter,
    private val googlePlayServices: GooglePlayServicesRepository,
    private val toolkitVersion: String = BuildConfig.APP_TOOLKIT_VERSION,
) : AboutRepository {

    override suspend fun getAboutInfo(): AboutInfo {
        diagnostics.logBreadcrumb(
            message = "About info load started",
            attributes = mapOf("source" to "AboutRepository"),
        )
        return AboutInfo(
            appVersion = buildInfo.versionName,
            appVersionCode = buildInfo.versionCode.toInt(),
            appToolkitVersion = toolkitVersion,
            googlePlayServicesVersion = googlePlayServices.getVersion(),
            deviceInfo = deviceInfoRepository.capture(),
            isDebugBuild = buildInfo.isDebugBuild,
        )
    }
}
