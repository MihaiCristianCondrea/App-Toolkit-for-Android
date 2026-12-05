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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.constants.AppToolkitDiConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.GithubConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.constants.DataStoreQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.sheets.IssueReporterSheet
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.transformers.decodeBase64Token
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.local.DefaultIssueReportHistoryDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.local.DeviceInfoDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.local.DeviceInfoLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.local.IssueReportHistoryDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.GithubTarget
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.models.IssueReporterConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.remote.IssueReporterRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.repositories.DefaultIssueReportHistoryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.repositories.DefaultIssueReporterRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.repositories.IssueReportHistoryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.repositories.IssueReporterRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.domain.usecases.ValidateIssueReportUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.IssueReporterBottomSheet
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.IssueReporterViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.effects.IssueReporterShakeManager
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.core.qualifier.qualifier
import org.koin.dsl.module

private val githubTokenQualifier = qualifier<GithubToken>()

/**
 * Bindings for the issue reporter.
 *
 * [config] is the host's answer to the one thing the feature cannot decide for itself: whether
 * shaking the device opens a report. It defaults to off, so a host that passes nothing registers no
 * sensor listener and behaves exactly as before the gesture existed.
 */
fun issueReporterModule(
    hostBuildConfig: AppToolkitHostBuildConfig,
    config: IssueReporterConfig = IssueReporterConfig(),
): Module = module {
    single<IssueReporterSheet> {
        IssueReporterSheet { onDismissRequest -> IssueReporterBottomSheet(onDismissRequest = onDismissRequest) }
    }
    single<IssueReporterRemoteDataSource> { IssueReporterRemoteDataSource(client = get()) }
    single<DeviceInfoDataSource> { DeviceInfoLocalDataSource(app = get(), dispatchers = get()) }
    single<IssueReporterRepository> {
        DefaultIssueReporterRepository(
            remoteDataSource = get(),
            deviceInfoDataSource = get(),
            diagnostics = get(),
        )
    }
    single<IssueReportHistoryDataSource> { DefaultIssueReportHistoryDataSource(dataStore = get(qualifier = named(DataStoreQualifiers.SETTINGS))) }
    single<IssueReportHistoryRepository> { DefaultIssueReportHistoryRepository(preferences = get()) }
    single<ValidateIssueReportUseCase> { ValidateIssueReportUseCase() }
    single<GithubTarget> {
        GithubTarget(
            username = GithubConstants.GITHUB_USER,
            repository = get(qualifier = named(AppToolkitDiConstants.GITHUB_REPOSITORY)),
        )
    }
    single<String>(githubTokenQualifier) { decodeBase64Token(encodedToken = hostBuildConfig.githubToken) }
    single<IssueReporterConfig> { config }
    single<IssueReporterShakeManager> {
        IssueReporterShakeManager(application = androidApplication(), config = get())
    }

    viewModel {
        IssueReporterViewModel(
            repository = get(),
            historyRepository = get(),
            validateReport = get(),
            githubTarget = get(),
            githubToken = get(qualifier = githubTokenQualifier),
            telemetryRepository = get(),
        )
    }
}
