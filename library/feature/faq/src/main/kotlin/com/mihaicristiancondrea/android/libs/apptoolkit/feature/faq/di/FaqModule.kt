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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.models.FaqVersionInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.constants.FaqEndpointConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.local.FaqLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.local.ResourceFaqLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.remote.FaqRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.remote.KtorFaqRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.repositories.DefaultFaqRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.repositories.FaqRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.data.transformers.faqCatalogUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.FaqViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.ForceInAppReviewUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Registers the FAQ sources, repository, and ViewModel for the host.
 *
 * A host replaces the bundled or the remote source alone by binding its own [FaqLocalDataSource] or
 * [FaqRemoteDataSource] in a module loaded after this one. [FaqRepository] keeps normalizing the
 * items, falling back from remote to local and tolerating a failing question source.
 *
 * @param hostBuildConfig Selects the catalog environment and identifies the host's catalog product.
 */
fun faqModule(hostBuildConfig: AppToolkitHostBuildConfig): Module = module {
    single { FaqVersionInfo(versionName = get<BuildInfo>().versionName) }
    single<FaqLocalDataSource> { ResourceFaqLocalDataSource(context = get()) }
    single<FaqRemoteDataSource> { KtorFaqRemoteDataSource(client = get()) }
    single<FaqRepository> {
        DefaultFaqRepository(
            localDataSource = get(),
            remoteDataSource = get(),
            catalogUrl = faqCatalogUrl(
                baseUrl = FaqEndpointConstants.FAQ_BASE_URL,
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
