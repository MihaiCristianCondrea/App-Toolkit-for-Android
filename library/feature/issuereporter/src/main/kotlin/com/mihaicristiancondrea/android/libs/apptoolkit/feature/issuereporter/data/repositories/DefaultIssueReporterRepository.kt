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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.network.data.remote.networkCall
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.DeviceInfoRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.mappers.toIssueReportDeviceInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.IssueReportDeviceInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.GithubTarget
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.Report
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.remote.IssueReporterRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.remote.mappers.toCreateIssueRequestDto

/**
 * Sends reports through [remoteDataSource] and captures device details through
 * [deviceInfoRepository], which moves its own platform reads off the main thread. Ktor suspends, so
 * sending needs no dispatcher.
 */
class DefaultIssueReporterRepository(
    private val remoteDataSource: IssueReporterRemoteDataSource,
    private val deviceInfoRepository: DeviceInfoRepository,
    private val installedApps: InstalledAppsRepository,
    private val hostPackageName: String,
    private val diagnostics: DiagnosticsReporter,
) : IssueReporterRepository {

    override suspend fun captureDeviceInfo(): IssueReportDeviceInfo {
        val version = installedApps.getInstallInfo(packageName = hostPackageName).versionInfo
        return deviceInfoRepository.capture().toIssueReportDeviceInfo(version = version)
    }

    /** The breadcrumb names the target repository and whether a token is set, never the token. */
    override suspend fun sendReport(
        report: Report,
        target: GithubTarget,
        token: String?,
    ): String {
        diagnostics.logBreadcrumb(
            message = "Issue report sending",
            attributes = mapOf(
                "targetRepo" to target.repository,
                "hasToken" to (!token.isNullOrBlank()).toString(),
            ),
        )
        return networkCall {
            remoteDataSource.createIssue(
                payload = report.toCreateIssueRequestDto(),
                target = target,
                token = token,
            )
        }
    }
}
