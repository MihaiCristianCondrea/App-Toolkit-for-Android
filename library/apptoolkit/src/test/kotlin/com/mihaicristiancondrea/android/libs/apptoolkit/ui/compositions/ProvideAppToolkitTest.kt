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

package com.mihaicristiancondrea.android.libs.apptoolkit.ui.compositions

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.NoOpTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.compositions.LocalRequestInAppReview
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions.LocalInAppUpdateRepository
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class ProvideAppToolkitTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `falls back safely when koin is not started`() {
        stopKoin()
        var telemetry: TelemetryRepository? = null
        var updateRepository: InAppUpdateRepository? = mockk()
        var requestReview: RequestInAppReviewUseCase? = mockk()

        compose.setContent {
            ProvideAppToolkit {
                telemetry = LocalTelemetry.current
                updateRepository = LocalInAppUpdateRepository.current
                requestReview = LocalRequestInAppReview.current
            }
        }
        compose.waitForIdle()

        assertSame(NoOpTelemetryRepository, telemetry)
        assertNull(updateRepository)
        assertNull(requestReview)
    }

    @Test
    fun `resolves telemetry update and review bindings from koin`() {
        val fakeTelemetry = FakeTelemetryRepository()
        val fakeUpdate = mockk<InAppUpdateRepository>()
        val fakeReview = mockk<RequestInAppReviewUseCase>()
        stopKoin()
        startKoin {
            modules(
                module {
                    single<TelemetryRepository> { fakeTelemetry }
                    single<InAppUpdateRepository> { fakeUpdate }
                    single<RequestInAppReviewUseCase> { fakeReview }
                },
            )
        }

        var resolvedTelemetry: TelemetryRepository? = null
        var resolvedUpdate: InAppUpdateRepository? = null
        var resolvedReview: RequestInAppReviewUseCase? = null

        compose.setContent {
            ProvideAppToolkit {
                resolvedTelemetry = LocalTelemetry.current
                resolvedUpdate = LocalInAppUpdateRepository.current
                resolvedReview = LocalRequestInAppReview.current
            }
        }
        compose.waitForIdle()

        assertSame(fakeTelemetry, resolvedTelemetry)
        assertSame(fakeUpdate, resolvedUpdate)
        assertSame(fakeReview, resolvedReview)
    }

    @Test
    fun `preserves outer composition local overrides over koin bindings`() {
        val koinTelemetry = FakeTelemetryRepository()
        val koinUpdate = mockk<InAppUpdateRepository>()
        val koinReview = mockk<RequestInAppReviewUseCase>()
        val outerTelemetry = FakeTelemetryRepository()
        val outerUpdate = mockk<InAppUpdateRepository>()
        val outerReview = mockk<RequestInAppReviewUseCase>()
        stopKoin()
        startKoin {
            modules(
                module {
                    single<TelemetryRepository> { koinTelemetry }
                    single<InAppUpdateRepository> { koinUpdate }
                    single<RequestInAppReviewUseCase> { koinReview }
                },
            )
        }

        var resolvedTelemetry: TelemetryRepository? = null
        var resolvedUpdate: InAppUpdateRepository? = null
        var resolvedReview: RequestInAppReviewUseCase? = null

        compose.setContent {
            CompositionLocalProvider(
                LocalTelemetry provides outerTelemetry,
                LocalInAppUpdateRepository provides outerUpdate,
                LocalRequestInAppReview provides outerReview,
            ) {
                ProvideAppToolkit {
                    resolvedTelemetry = LocalTelemetry.current
                    resolvedUpdate = LocalInAppUpdateRepository.current
                    resolvedReview = LocalRequestInAppReview.current
                }
            }
        }
        compose.waitForIdle()

        assertSame(outerTelemetry, resolvedTelemetry)
        assertSame(outerUpdate, resolvedUpdate)
        assertSame(outerReview, resolvedReview)
    }
}
