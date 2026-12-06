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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.constants.DataStoreQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.local.DefaultReviewPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.local.ReviewPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote.DefaultReviewRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote.ReviewRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.DefaultReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.ReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.ForceInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Binds the Play in-app review preference source, remote source, repository, and use cases. */
val reviewModule: Module
    get() = module {
        single<ReviewPreferencesDataSource> {
            DefaultReviewPreferencesDataSource(
                dataStore = get(qualifier = named(DataStoreQualifiers.SETTINGS)),
            )
        }
        single<ReviewRemoteDataSource> {
            DefaultReviewRemoteDataSource(dispatchers = get())
        }
        single<ReviewRepository> {
            DefaultReviewRepository(
                preferences = get(),
                remoteDataSource = get(),
            )
        }
        single<RequestInAppReviewUseCase> { RequestInAppReviewUseCase(reviewRepository = get()) }
        single<ForceInAppReviewUseCase> { ForceInAppReviewUseCase(reviewRepository = get()) }
    }
