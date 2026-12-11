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

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.constants.DataStoreQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote.DefaultReviewRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote.ReviewRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.DefaultReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.ReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.ForceInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.jupiter.api.Test
import org.koin.core.KoinApplication
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class ReviewModuleTest {

    @Test
    fun `reviewModule binds remote data source, repository, and use cases per graph`() {
        val first = createGraph()
        val second = createGraph()
        try {
            val remote = first.koin.get<ReviewRemoteDataSource>()
            val repository = first.koin.get<ReviewRepository>()
            assertIs<DefaultReviewRemoteDataSource>(remote)
            assertIs<DefaultReviewRepository>(repository)
            assertSame(remote, first.koin.get<ReviewRemoteDataSource>())
            assertSame(repository, first.koin.get<ReviewRepository>())
            assertSame(
                first.koin.get<RequestInAppReviewUseCase>(),
                first.koin.get<RequestInAppReviewUseCase>(),
            )
            assertSame(
                first.koin.get<ForceInAppReviewUseCase>(),
                first.koin.get<ForceInAppReviewUseCase>(),
            )
            assertNotSame(remote, second.koin.get<ReviewRemoteDataSource>())
            assertNotSame(repository, second.koin.get<ReviewRepository>())
        } finally {
            first.close()
            second.close()
        }
    }

    private fun createGraph(): KoinApplication = koinApplication {
        modules(
            module {
                single<DataStore<Preferences>>(named(DataStoreQualifiers.SETTINGS)) {
                    FakePreferencesDataStore()
                }
                single<DispatcherProvider> { TestDispatchers(UnconfinedTestDispatcher()) }
            },
            reviewModule,
        )
    }
}
