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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.constants.FaqEndpointConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.extensions.faqCatalogUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.local.FaqLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.remote.FaqRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.repositories.DefaultFaqRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.repositories.FaqRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.FaqViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.models.AppVersionInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.ForceInAppReviewUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Registers the FAQ sources, repository, ViewModel and [AppVersionInfo] for the host.
 *
 * @param hostBuildConfig Selects the catalog environment, identifies the host's catalog product and
 * supplies the version the app bar's version dialog shows.
 */
fun faqModule(hostBuildConfig: AppToolkitHostBuildConfig): Module = module {
    single<AppVersionInfo> {
        AppVersionInfo(
            versionName = hostBuildConfig.versionName,
            versionCode = hostBuildConfig.versionCode,
        )
    }
    single<FaqLocalDataSource> { FaqLocalDataSource(context = get()) }
    single<FaqRemoteDataSource> { FaqRemoteDataSource(client = get()) }
    single<FaqRepository> {
        DefaultFaqRepository(
            localDataSource = get(),
            remoteDataSource = get(),
            catalogUrl = FaqEndpointConstants.FAQ_BASE_URL.faqCatalogUrl(
                isDebugBuild = hostBuildConfig.isDebugBuild,
            ),
            productId = hostBuildConfig.faqProductId,
            diagnostics = get(),
        )
    }
    viewModel {
        FaqViewModel(
            faqRepository = get(),
            forceInAppReviewUseCase = get<ForceInAppReviewUseCase>(),
            telemetryRepository = get(),
        )
    }
}
